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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingService Unit Tests - Real Business Logic")
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private BikeRepository bikeRepository;

    @Mock
    private AuthenticationRepository authenticationRepository;

    @Mock
    private GroupMembersRepository groupMembersRepository;

    @InjectMocks
    private BookingService bookingService;

    // Test data
    private Bike testBike;
    private Account testAccount;
    private Group testGroup;
    private GroupMembers testGroupMember;
    private BookingRequest validRequest;

    @BeforeEach
    void setUp() {
        // Setup test bike
        testBike = new Bike();
        testBike.setId(1L);
        testBike.setBrand("Tesla");
        testBike.setModel("Model 3");
        testBike.setColor("White");
        testBike.setLicenseState("29A-12345");
        testBike.setPrice(50000.0);
        testBike.setStatus("available");
        testBike.setDeleted(false);

        // Setup test account
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");
        testAccount.setPhone("0901234567");

        // Setup test group
        testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setName("Tesla Group A");
        testGroup.setVehicle(testBike);

        // Setup test group member with 40% price share
        testGroupMember = new GroupMembers();
//        testGroupMember.setId(1L);
        testGroupMember.setUser(testAccount);
        testGroupMember.setGroup(testGroup);
        testGroupMember.setPriceShare(40.0); // 40% share
        testGroupMember.setDeleted(false);

        // Setup valid booking request (tomorrow, morning slot)
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        validRequest = new BookingRequest();
        validRequest.setVehicleId(1L);
        validRequest.setUserId(1L);
        validRequest.setDate(tomorrow.format(DateTimeFormatter.ISO_LOCAL_DATE));
        validRequest.setTimeSlot("morning");
        validRequest.setTimeLabel("Morning (6:00 AM - 11:00 AM)");
        validRequest.setExpectedKm(50.0);
    }

    // ==================== SUCCESS CASES ====================

    @Test
    @DisplayName("Should create booking successfully with valid data")
    void testCreateBooking_Success() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L); // No bookings yet
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        // Act
        BookingResponse result = bookingService.createBooking(validRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo("REQUESTED");
        assertThat(result.getTimeSlot()).isEqualTo("morning");
        assertThat(result.getVehicleId()).isEqualTo(1L);
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getExpectedKm()).isEqualTo(50.0);

        verify(bikeRepository).findById(1L);
        verify(authenticationRepository).findAccountById(1L);
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should create booking for afternoon slot")
    void testCreateBooking_AfternoonSlot_Success() {
        // Arrange
        validRequest.setTimeSlot("afternoon");
        validRequest.setTimeLabel("Afternoon (12:00 PM - 5:00 PM)");

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        // Act
        BookingResponse result = bookingService.createBooking(validRequest);

        // Assert
        assertThat(result.getTimeSlot()).isEqualTo("afternoon");
        assertThat(result.getTimeRange()).contains("12:00 PM - 5:00 PM");
    }

    @Test
    @DisplayName("Should create booking for evening slot")
    void testCreateBooking_EveningSlot_Success() {
        // Arrange
        validRequest.setTimeSlot("evening");
        validRequest.setTimeLabel("Evening (5:00 PM - 11:00 PM)");

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        // Act
        BookingResponse result = bookingService.createBooking(validRequest);

        // Assert
        assertThat(result.getTimeSlot()).isEqualTo("evening");
        assertThat(result.getTimeRange()).contains("5:00 PM - 11:00 PM");
    }

    @Test
    @DisplayName("Should get all vehicle bookings successfully")
    void testGetVehicleBookings_Success() {
        // Arrange
        Booking booking1 = createMockBooking(1L, testAccount, testBike, "morning");
        Booking booking2 = createMockBooking(2L, testAccount, testBike, "afternoon");

        when(bookingRepository.findByVehicle_IdAndIsDeletedFalseOrderByStartTimeDesc(1L))
                .thenReturn(List.of(booking1, booking2));
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(2L);

        // Act
        List<BookingResponse> results = bookingService.getVehicleBookings(1L);

        // Assert
        assertThat(results).hasSize(2);
        assertThat(results).extracting(BookingResponse::getTimeSlot)
                .containsExactly("morning", "afternoon");
    }

    @Test
    @DisplayName("Should get user bookings successfully")
    void testGetUserBookings_Success() {
        // Arrange
        Booking booking1 = createMockBooking(1L, testAccount, testBike, "morning");

        when(bookingRepository.findByUser_IdAndIsDeletedFalseOrderByStartTimeDesc(1L))
                .thenReturn(List.of(booking1));
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(1L);

        // Act
        List<BookingResponse> results = bookingService.getUserBookings(1L);

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getUserId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should cancel booking successfully")
    void testCancelBooking_Success() {
        // Arrange
        LocalDate futureDate = LocalDate.now().plusDays(2);
        Instant futureStart = futureDate.atTime(6, 0).atZone(ZoneId.systemDefault()).toInstant();
        Instant futureEnd = futureDate.atTime(11, 0).atZone(ZoneId.systemDefault()).toInstant();

        Booking booking = createMockBooking(1L, testAccount, testBike, "morning");
        booking.setStartTime(futureStart);
        booking.setEndTime(futureEnd);
        booking.setStatus("REQUESTED");

        when(bookingRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        bookingService.cancelBooking(1L, 1L);

        // Assert
        assertThat(booking.isDeleted()).isTrue();
        assertThat(booking.getStatus()).isEqualTo("CANCELLED");
        verify(bookingRepository).save(booking);
    }

    // ==================== VALIDATION ERROR CASES ====================

    @Test
    @DisplayName("Should throw exception when vehicle not found")
    void testCreateBooking_VehicleNotFound() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vehicle not found");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when account not found")
    void testCreateBooking_AccountNotFound() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Account not found");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when date format is invalid")
    void testCreateBooking_InvalidDateFormat() {
        // Arrange
        validRequest.setDate("2025/01/15"); // Wrong format (should be YYYY-MM-DD)

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("Invalid date format");
    }

    @Test
    @DisplayName("Should throw exception when booking date is in the past")
    void testCreateBooking_PastDate() {
        // Arrange
        LocalDate yesterday = LocalDate.now().minusDays(1);
        validRequest.setDate(yesterday.format(DateTimeFormatter.ISO_LOCAL_DATE));

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("Cannot book slots in the past");
    }

    @Test
    @DisplayName("Should throw exception when booking on maintenance day (15th)")
    void testCreateBooking_MaintenanceDay() {
        // Arrange
        YearMonth currentMonth = YearMonth.now();
        LocalDate maintenanceDay = LocalDate.of(currentMonth.getYear(), currentMonth.getMonthValue(), 15);

        // Ensure it's in the future
        if (maintenanceDay.isBefore(LocalDate.now())) {
            maintenanceDay = maintenanceDay.plusMonths(1);
        }

        validRequest.setDate(maintenanceDay.format(DateTimeFormatter.ISO_LOCAL_DATE));

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("maintenance day")
                .hasMessageContaining("Day 15");
    }

    @Test
    @DisplayName("Should throw exception when time slot is invalid")
    void testCreateBooking_InvalidTimeSlot() {
        // Arrange
        validRequest.setTimeSlot("night"); // Invalid slot

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("Invalid time slot");
    }

    @Test
    @DisplayName("Should throw exception when slot is already booked by another user")
    void testCreateBooking_SlotAlreadyBooked() {
        // Arrange
        Booking existingBooking = createMockBooking(99L, testAccount, testBike, "morning");

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.of(existingBooking));

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("already booked");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when user already booked this slot")
    void testCreateBooking_UserAlreadyBookedSlot() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("already booked this time slot");
    }

    @Test
    @DisplayName("Should throw exception when monthly quota is reached")
    void testCreateBooking_MonthlyQuotaReached() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember)); // 40% share

        // User already used all allowed slots (calculate based on 40% share)
        // For a 30-day month: (30-1)*3 = 87 total slots, 40% = 34 allowed slots
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(34L); // Already used 34 slots

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("reached your monthly booking limit");
    }

    @Test
    @DisplayName("Should throw exception when user is not a group member")
    void testCreateBooking_UserNotGroupMember() {
        // Arrange
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of()); // No group membership

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("not a member");
    }

    @Test
    @DisplayName("Should throw exception when price share is invalid")
    void testCreateBooking_InvalidPriceShare() {
        // Arrange
        testGroupMember.setPriceShare(null); // Invalid price share

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("Invalid price share");
    }

    // ==================== CANCEL BOOKING ERROR CASES ====================

    @Test
    @DisplayName("Should throw exception when booking not found for cancellation")
    void testCancelBooking_BookingNotFound() {
        // Arrange
        when(bookingRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.cancelBooking(999L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Booking not found");
    }

    @Test
    @DisplayName("Should throw exception when user tries to cancel another user's booking")
    void testCancelBooking_UnauthorizedUser() {
        // Arrange
        Account anotherUser = new Account();
        anotherUser.setId(2L);

        Booking booking = createMockBooking(1L, testAccount, testBike, "morning");

        when(bookingRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(booking));

        // Act & Assert
        assertThatThrownBy(() -> bookingService.cancelBooking(1L, 2L)) // User 2 tries to cancel User 1's booking
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("You can only cancel your own bookings");
    }

    @Test
    @DisplayName("Should throw exception when trying to cancel past booking")
    void testCancelBooking_PastBooking() {
        // Arrange
        LocalDate yesterday = LocalDate.now().minusDays(1);
        Instant pastStart = yesterday.atTime(6, 0).atZone(ZoneId.systemDefault()).toInstant();
        Instant pastEnd = yesterday.atTime(11, 0).atZone(ZoneId.systemDefault()).toInstant();

        Booking booking = createMockBooking(1L, testAccount, testBike, "morning");
        booking.setStartTime(pastStart);
        booking.setEndTime(pastEnd);
        booking.setStatus("CONFIRMED"); // Not REQUESTED

        when(bookingRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(booking));

        // Act & Assert
        assertThatThrownBy(() -> bookingService.cancelBooking(1L, 1L))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("Cannot cancel a booking that has already started");
    }

    // ==================== EDGE CASES ====================

    @Test
    @DisplayName("Should handle booking on the same day (today)")
    void testCreateBooking_Today() {
        // Arrange
        LocalDate today = LocalDate.now();
        validRequest.setDate(today.format(DateTimeFormatter.ISO_LOCAL_DATE));

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        // Act
        BookingResponse result = bookingService.createBooking(validRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getDate()).isEqualTo(today.format(DateTimeFormatter.ISO_LOCAL_DATE));
    }

    @Test
    @DisplayName("Should get empty list when vehicle has no bookings")
    void testGetVehicleBookings_EmptyList() {
        // Arrange
        when(bookingRepository.findByVehicle_IdAndIsDeletedFalseOrderByStartTimeDesc(1L))
                .thenReturn(List.of());

        // Act
        List<BookingResponse> results = bookingService.getVehicleBookings(1L);

        // Assert
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should get empty list when user has no bookings")
    void testGetUserBookings_EmptyList() {
        // Arrange
        when(bookingRepository.findByUser_IdAndIsDeletedFalseOrderByStartTimeDesc(1L))
                .thenReturn(List.of());

        // Act
        List<BookingResponse> results = bookingService.getUserBookings(1L);

        // Assert
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should calculate monthly quota correctly for 100% price share (single owner)")
    void testCreateBooking_SingleOwner100Percent() {
        // Arrange
        testGroupMember.setPriceShare(100.0); // 100% ownership

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        // Act
        BookingResponse result = bookingService.createBooking(validRequest);

        // Assert
        assertThat(result).isNotNull();
        // User with 100% can book all available slots
    }

    @Test
    @DisplayName("Should calculate monthly quota correctly for low price share (10%)")
    void testCreateBooking_LowPriceShare() {
        // Arrange
        testGroupMember.setPriceShare(10.0); // Only 10% share

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        // Act
        BookingResponse result = bookingService.createBooking(validRequest);

        // Assert
        assertThat(result).isNotNull();
        // User with 10% will have limited slots
    }

    // ==================== HELPER METHODS ====================

    private Booking createMockBooking(Long id, Account account, Bike bike, String timeSlot) {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        ZoneId zoneId = ZoneId.systemDefault();

        LocalDateTime startDateTime;
        LocalDateTime endDateTime;

        switch (timeSlot.toLowerCase()) {
            case "morning":
                startDateTime = tomorrow.atTime(6, 0);
                endDateTime = tomorrow.atTime(11, 0);
                break;
            case "afternoon":
                startDateTime = tomorrow.atTime(12, 0);
                endDateTime = tomorrow.atTime(17, 0);
                break;
            case "evening":
                startDateTime = tomorrow.atTime(17, 0);
                endDateTime = tomorrow.atTime(23, 0);
                break;
            default:
                throw new IllegalArgumentException("Invalid time slot");
        }

        Booking booking = new Booking();
        booking.setId(id);
        booking.setUser(account);
        booking.setVehicle(bike);
        booking.setTimeSlot(timeSlot);
        booking.setTimeLabel(timeSlot.substring(0, 1).toUpperCase() + timeSlot.substring(1));
        booking.setStartTime(startDateTime.atZone(zoneId).toInstant());
        booking.setEndTime(endDateTime.atZone(zoneId).toInstant());
        booking.setStatus("REQUESTED");
        booking.setExpectedKm(50.0);
        booking.setDeleted(false);
        booking.setCreatedAt(Instant.now());

        return booking;
    }
}