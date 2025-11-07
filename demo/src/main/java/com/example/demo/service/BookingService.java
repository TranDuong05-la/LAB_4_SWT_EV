package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.exception.exceptions.BookingException;
import com.example.demo.exception.exceptions.InvalidRequestException;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.model.request.BookingRequest;
import com.example.demo.model.response.BookingResponse;
import com.example.demo.reponsitory.AuthenticationRepository;
import com.example.demo.reponsitory.BikeRepository;
import com.example.demo.reponsitory.BookingRepository;
import com.example.demo.reponsitory.GroupMembersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    @Autowired
    private final BookingRepository bookingRepository;
    @Autowired
    private final BikeRepository bikeRepository;
    @Autowired
    private final AuthenticationRepository authenticationRepository;
    @Autowired
    private final GroupMembersRepository groupMembersRepository;

    private static final int TOTAL_SLOTS_PER_DAY = 3;
    private static final int MAINTENANCE_DAY = 15;

    /**
     * Create booking - Main API endpoint for FE
     */
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Creating booking for vehicle: {} by user: {}", request.getVehicleId(), request.getUserId());

        try {
            // 1. Validate vehicle exists
            Bike vehicle = bikeRepository.findById(request.getVehicleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.getVehicleId()));

            // 2. Validate account exists
            Account account = authenticationRepository.findAccountById(request.getUserId());
            if (account == null) {
                throw new ResourceNotFoundException("Account not found with id: " + request.getUserId());
            }

            // 3. Parse and validate date
            LocalDate bookingDate = parseAndValidateDate(request.getDate());

            // 4. Check maintenance day (15th)
            if (bookingDate.getDayOfMonth() == MAINTENANCE_DAY) {
                throw new BookingException(
                        "Cannot book on maintenance day (Day 15 of every month). Please select another date."
                );
            }

            // 5. Validate time slot
            if (!isValidTimeSlot(request.getTimeSlot())) {
                throw new InvalidRequestException("Invalid time slot. Must be 'morning', 'afternoon', or 'evening'");
            }

            // 6. Check if slot is already booked
            bookingRepository.findActiveBookingByVehicleAndSlot(
                    request.getVehicleId(),
                    request.getTimeSlot(),
                    bookingDate
            ).ifPresent(existingBooking -> {
                throw new BookingException(
                        String.format("Time slot '%s' on %s is already booked for this vehicle",
                                request.getTimeSlot(),
                                bookingDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                );
            });

            // 7. Check if user already booked this slot
            if (bookingRepository.existsUserBookingForSlot(
                    request.getUserId(),
                    request.getVehicleId(),
                    request.getTimeSlot(),
                    bookingDate)) {
                throw new BookingException("You have already booked this time slot");
            }

            // 8. Validate monthly slot quota
            int year = bookingDate.getYear();
            int month = bookingDate.getMonthValue();
            validateMonthlySlotQuota(request.getUserId(), request.getVehicleId(), year, month);

            // 9. Calculate time range
            Instant[] timeRange = calculateTimeRange(bookingDate, request.getTimeSlot());
            Instant startTime = timeRange[0];
            Instant endTime = timeRange[1];

            // 10. Create booking
            Booking booking = new Booking();
            booking.setVehicle(vehicle);
            booking.setUser(account);
            booking.setStartTime(startTime);
            booking.setEndTime(endTime);
            booking.setTimeSlot(request.getTimeSlot());
            booking.setTimeLabel(request.getTimeLabel());
            booking.setExpectedKm(request.getExpectedKm() != null ? request.getExpectedKm() : 0.0);
            booking.setStatus("REQUESTED");
            booking.setCreatedAt(Instant.now());
            booking.setDeleted(false);

            Booking savedBooking = bookingRepository.save(booking);
            log.info("Booking created successfully with id: {}", savedBooking.getId());

            return convertToResponse(savedBooking);

        } catch (ResourceNotFoundException | BookingException | InvalidRequestException e) {
            log.error("Error creating booking: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error creating booking", e);
            throw new BookingException("Failed to create booking: " + e.getMessage(), e);
        }
    }

    /**
     * Validate monthly slot quota based on price_share
     */
    private void validateMonthlySlotQuota(Long userId, Long vehicleId, int year, int month) {
        // Get GroupMember info to know price_share
        GroupMembers groupMember = groupMembersRepository.findByUser_IdAndDeletedFalse(userId).stream()
                .filter(gm -> Objects.equals(gm.getGroup().getVehicle().getId(), vehicleId))
                .findFirst()
                .orElseThrow(() -> new BookingException(
                        "You are not a member of any group for this vehicle. Cannot book."
                ));

        Double priceShare = groupMember.getPriceShare();
        if (priceShare == null || priceShare <= 0) {
            throw new BookingException("Invalid price share. Cannot calculate slot quota.");
        }

        // Calculate days in month
        YearMonth yearMonth = YearMonth.of(year, month);
        int daysInMonth = yearMonth.lengthOfMonth();

        // Subtract maintenance day (15th)
        int availableDays = daysInMonth - 1;

        // Total available slots in month
        int totalAvailableSlots = availableDays * TOTAL_SLOTS_PER_DAY;

        // Allowed slots for user = totalAvailableSlots * (priceShare / 100)
        int allowedSlots = (int) Math.floor(totalAvailableSlots * (priceShare / 100.0));

        // Count used slots
        long usedSlots = bookingRepository.countUserBookingsInMonth(userId, vehicleId, year, month);

        // Check if user has remaining slots
        if (usedSlots >= allowedSlots) {
            throw new BookingException(String.format(
                    "You have reached your monthly booking limit. " +
                            "Used: %d/%d slots (based on your %.1f%% share for %02d/%d). " +
                            "Cannot book more slots this month.",
                    usedSlots, allowedSlots, priceShare, month, year
            ));
        }

        log.info("User {} can still book {} more slots in {}/{}. (Used: {}, Allowed: {}, Share: {}%)",
                userId, (allowedSlots - usedSlots), month, year, usedSlots, allowedSlots, priceShare);
    }

    /**
     * Get all bookings for a vehicle (for FE calendar)
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getVehicleBookings(Long vehicleId) {
        log.info("Fetching bookings for vehicle: {}", vehicleId);

        List<Booking> bookings = bookingRepository.findByVehicle_IdAndIsDeletedFalseOrderByStartTimeDesc(vehicleId);

        return bookings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all bookings (for admin/staff)
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        log.info("Fetching all bookings");

        List<Booking> bookings = bookingRepository.findAll();

        return bookings.stream()
                .filter(booking -> !booking.isDeleted())
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get user bookings (for booking history)
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getUserBookings(Long userId) {
        log.info("Fetching bookings for user: {}", userId);

        List<Booking> bookings = bookingRepository.findByUser_IdAndIsDeletedFalseOrderByStartTimeDesc(userId);

        return bookings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Cancel/Delete booking
     */
    @Transactional
    public void cancelBooking(Long id, Long userId) {
        log.info("Cancelling booking with id: {} by user: {}", id, userId);

        Booking booking = bookingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        // Check if user owns this booking
        if (!Objects.equals(booking.getUser().getId(), userId)) {
            throw new BookingException("You can only cancel your own bookings");
        }

        // Can only cancel future bookings or REQUESTED status
        if (booking.getStartTime().isBefore(Instant.now()) &&
                !booking.getStatus().equals("REQUESTED")) {
            throw new BookingException("Cannot cancel a booking that has already started");
        }

        booking.setDeleted(true);
        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        log.info("Booking cancelled successfully");
    }

    /**
     * Parse and validate date
     */
    private LocalDate parseAndValidateDate(String dateStr) {
        LocalDate bookingDate;
        try {
            bookingDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException("Invalid date format. Please use YYYY-MM-DD format");
        }

        // Cannot book past dates
        if (bookingDate.isBefore(LocalDate.now())) {
            throw new BookingException("Cannot book slots in the past. Please select today or a future date");
        }

        return bookingDate;
    }

    /**
     * Validate time slot
     */
    private boolean isValidTimeSlot(String timeSlot) {
        return timeSlot != null &&
                (timeSlot.equalsIgnoreCase("morning") ||
                        timeSlot.equalsIgnoreCase("afternoon") ||
                        timeSlot.equalsIgnoreCase("evening"));
    }

    /**
     * Calculate time range
     */
    private Instant[] calculateTimeRange(LocalDate date, String timeSlot) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDateTime startDateTime;
        LocalDateTime endDateTime;

        switch (timeSlot.toLowerCase()) {
            case "morning":
                startDateTime = date.atTime(6, 0);
                endDateTime = date.atTime(11, 0);
                break;
            case "afternoon":
                startDateTime = date.atTime(12, 0);
                endDateTime = date.atTime(17, 0);
                break;
            case "evening":
                startDateTime = date.atTime(17, 0);
                endDateTime = date.atTime(23, 0);
                break;
            default:
                throw new InvalidRequestException("Invalid time slot: " + timeSlot);
        }

        return new Instant[]{
                startDateTime.atZone(zoneId).toInstant(),
                endDateTime.atZone(zoneId).toInstant()
        };
    }

    /**
     * Convert to Response (for FE)
     */
    private BookingResponse convertToResponse(Booking booking) {
        String date = formatDate(booking.getStartTime());
        String timeRange = getTimeRangeFromSlot(booking.getTimeSlot());

        BookingResponse response = BookingResponse.builder()
                .id(booking.getId())
                .date(date)
                .timeSlot(booking.getTimeSlot())
                .timeLabel(booking.getTimeLabel())
                .timeRange(timeRange)
                .vehicleId(booking.getVehicle().getId())
//                .vehiclePlate(booking.getVehicle().getPlate())
                .vehicleBrand(booking.getVehicle().getBrand())
                .vehicleModel(booking.getVehicle().getModel())
                .user(booking.getUser().getUsername())
                .userId(booking.getUser().getId())
                .userEmail(booking.getUser().getEmail())
                .expectedKm(booking.getExpectedKm())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .startTime(booking.getStartTime())
                .endTime(booking.getEndTime())
                .groupId(booking.getGroup() != null ? booking.getGroup().getId() : null)
                .isDeleted(booking.isDeleted())
                .build();

        // Calculate slot quota info
        try {
            LocalDate bookingDate = LocalDate.parse(date);
            int year = bookingDate.getYear();
            int month = bookingDate.getMonthValue();

            GroupMembers groupMember = groupMembersRepository.findByUser_IdAndDeletedFalse(booking.getUser().getId()).stream()
                    .filter(gm -> Objects.equals(gm.getGroup().getVehicle().getId(), booking.getVehicle().getId()))
                    .findFirst()
                    .orElse(null);

            if (groupMember != null && groupMember.getPriceShare() != null) {
                YearMonth yearMonth = YearMonth.of(year, month);
                int daysInMonth = yearMonth.lengthOfMonth();
                int availableDays = daysInMonth - 1;
                int totalAvailableSlots = availableDays * TOTAL_SLOTS_PER_DAY;
                int allowedSlots = (int) Math.floor(totalAvailableSlots * (groupMember.getPriceShare() / 100.0));

                long usedSlots = bookingRepository.countUserBookingsInMonth(
                        booking.getUser().getId(),
                        booking.getVehicle().getId(),
                        year,
                        month
                );

                response.setUsedSlotsThisMonth((int) usedSlots);
                response.setTotalSlotsAllowed(allowedSlots);
                response.setRemainingSlots((int) (allowedSlots - usedSlots));
            }
        } catch (Exception e) {
            log.warn("Could not calculate slot quota info: {}", e.getMessage());
        }

        return response;
    }

    /**
     * Format date
     */
    private String formatDate(Instant instant) {
        return instant.atZone(ZoneId.systemDefault())
                .toLocalDate()
                .format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    /**
     * Get time range from slot
     */
    private String getTimeRangeFromSlot(String timeSlot) {
        switch (timeSlot.toLowerCase()) {
            case "morning":
                return "6:00 AM - 11:00 AM";
            case "afternoon":
                return "12:00 PM - 5:00 PM";
            case "evening":
                return "5:00 PM - 11:00 PM";
            default:
                return "";
        }
    }
}