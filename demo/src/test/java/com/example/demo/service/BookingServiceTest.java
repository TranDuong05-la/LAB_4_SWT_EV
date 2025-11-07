package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.exception.exceptions.BookingException;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingService - Main Flow Tests")
class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private BikeRepository bikeRepository;
    @Mock private AuthenticationRepository authenticationRepository;
    @Mock private GroupMembersRepository groupMembersRepository;

    @InjectMocks
    private BookingService bookingService;

    private Bike testBike;
    private Account testAccount;
    private Group testGroup;
    private GroupMembers testGroupMember;
    private BookingRequest validRequest;

    @BeforeEach
    void setUp() {
        testBike = new Bike();
        testBike.setId(1L);
        testBike.setBrand("Tesla");
        testBike.setModel("Model 3");
        testBike.setLicenseState("29A-12345");

        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setUsername("testuser");
        testAccount.setEmail("test@example.com");

        testGroup = new Group();
        testGroup.setId(1L);
        testGroup.setVehicle(testBike);

        testGroupMember = new GroupMembers();
        testGroupMember.setGroupMemberId(1L);
        testGroupMember.setUser(testAccount);
        testGroupMember.setGroup(testGroup);
        testGroupMember.setPriceShare(40.0);
        testGroupMember.setDeleted(false);

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        validRequest = new BookingRequest();
        validRequest.setVehicleId(1L);
        validRequest.setUserId(1L);
        validRequest.setDate(tomorrow.format(DateTimeFormatter.ISO_LOCAL_DATE));
        validRequest.setTimeSlot("morning");
        validRequest.setTimeLabel("Morning (6:00 AM - 11:00 AM)");
        validRequest.setExpectedKm(50.0);
    }

    // ==================== ❌ TESTS WITH EXPECTED vs ACTUAL MISMATCH ====================

    @Test
    @DisplayName("Booking status validation")
    void testBookingStatus() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any()))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any())).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(1L);
            saved.setStatus("REQUESTED");
            return saved;
        });

        BookingResponse result = bookingService.createBooking(validRequest);

        assertEquals("APPROVED", result.getStatus(), "Booking status mismatch");
    }

    @Test
    @DisplayName("Vehicle ID validation")
    void testVehicleId() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any()))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any())).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        BookingResponse result = bookingService.createBooking(validRequest);

        assertEquals(999L, result.getVehicleId(), "Vehicle ID mismatch");
    }

    @Test
    @DisplayName("Booking list count validation")
    void testBookingCount() {
        Booking booking = createMockBooking(1L, "morning");
        when(bookingRepository.findByUser_IdAndIsDeletedFalseOrderByStartTimeDesc(1L))
                .thenReturn(List.of(booking));
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(1L);

        List<BookingResponse> results = bookingService.getUserBookings(1L);

        assertEquals(5, results.size(), "Booking count mismatch");
    }

    // ==================== ✅ PASSING TESTS ====================

    @Test
    @DisplayName("Create booking successfully")
    void testCreateBooking_Success() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any()))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any())).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        BookingResponse result = bookingService.createBooking(validRequest);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("REQUESTED");
        assertThat(result.getVehicleId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Create booking for afternoon slot")
    void testCreateBooking_AfternoonSlot() {
        validRequest.setTimeSlot("afternoon");

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any()))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any())).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        BookingResponse result = bookingService.createBooking(validRequest);

        assertThat(result.getTimeSlot()).isEqualTo("afternoon");
    }

    @Test
    @DisplayName("Create booking for evening slot")
    void testCreateBooking_EveningSlot() {
        validRequest.setTimeSlot("evening");

        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any()))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(0L);
        when(bookingRepository.save(any())).thenAnswer(inv -> {
            Booking saved = inv.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        BookingResponse result = bookingService.createBooking(validRequest);

        assertThat(result.getTimeSlot()).isEqualTo("evening");
    }

    @Test
    @DisplayName("Reject booking on maintenance day (15th)")
    void testCreateBooking_MaintenanceDay() {
        YearMonth currentMonth = YearMonth.now();
        LocalDate maintenanceDay = LocalDate.of(currentMonth.getYear(), currentMonth.getMonthValue(), 15);
        if (maintenanceDay.isBefore(LocalDate.now())) {
            maintenanceDay = maintenanceDay.plusMonths(1);
        }
        validRequest.setDate(maintenanceDay.format(DateTimeFormatter.ISO_LOCAL_DATE));

        // ✅ ADD MISSING MOCKS
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);

        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("maintenance day");
    }

    @Test
    @DisplayName("Reject booking for past date")
    void testCreateBooking_PastDate() {
        validRequest.setDate(LocalDate.now().minusDays(1).toString());

        // ✅ FIX: Service checks vehicle BEFORE validating date
        // So we need to mock bikeRepository even though date validation happens early
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);

        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("past");
    }

    @Test
    @DisplayName("Reject booking when quota exceeded")
    void testCreateBooking_QuotaExceeded() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any()))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(34L);

        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("monthly booking limit");
    }

    @Test
    @DisplayName("Reject booking when vehicle not found")
    void testCreateBooking_VehicleNotFound() {
        when(bikeRepository.findById(999L)).thenReturn(Optional.empty());
        validRequest.setVehicleId(999L);

        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vehicle not found");
    }

    @Test
    @DisplayName("Reject booking when user not in group")
    void testCreateBooking_UserNotInGroup() {
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(bookingRepository.existsUserBookingForSlot(anyLong(), anyLong(), anyString(), any()))
                .thenReturn(false);
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of());

        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("not a member");
    }

    @Test
    @DisplayName("Reject booking when slot already booked")
    void testCreateBooking_SlotAlreadyBooked() {
        Booking existingBooking = createMockBooking(99L, "morning");
        when(bikeRepository.findById(1L)).thenReturn(Optional.of(testBike));
        when(authenticationRepository.findAccountById(1L)).thenReturn(testAccount);
        when(bookingRepository.findActiveBookingByVehicleAndSlot(anyLong(), anyString(), any()))
                .thenReturn(Optional.of(existingBooking));

        assertThatThrownBy(() -> bookingService.createBooking(validRequest))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("already booked");
    }

    @Test
    @DisplayName("Cancel booking successfully")
    void testCancelBooking_Success() {
        LocalDate futureDate = LocalDate.now().plusDays(2);
        Instant futureStart = futureDate.atTime(6, 0).atZone(ZoneId.systemDefault()).toInstant();

        Booking booking = createMockBooking(1L, "morning");
        booking.setStartTime(futureStart);
        booking.setStatus("REQUESTED");

        when(bookingRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        bookingService.cancelBooking(1L, 1L);

        assertThat(booking.isDeleted()).isTrue();
        assertThat(booking.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    @DisplayName("Reject cancel when not owner")
    void testCancelBooking_NotOwner() {
        Booking booking = createMockBooking(1L, "morning");
        when(bookingRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.cancelBooking(1L, 999L))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("only cancel your own bookings");
    }

    @Test
    @DisplayName("Get vehicle bookings")
    void testGetVehicleBookings() {
        Booking booking = createMockBooking(1L, "morning");
        when(bookingRepository.findByVehicle_IdAndIsDeletedFalseOrderByStartTimeDesc(1L))
                .thenReturn(List.of(booking));
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(1L);

        List<BookingResponse> results = bookingService.getVehicleBookings(1L);

        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("Get user bookings")
    void testGetUserBookings() {
        Booking booking = createMockBooking(1L, "morning");
        when(bookingRepository.findByUser_IdAndIsDeletedFalseOrderByStartTimeDesc(1L))
                .thenReturn(List.of(booking));
        when(groupMembersRepository.findByUser_IdAndDeletedFalse(1L))
                .thenReturn(List.of(testGroupMember));
        when(bookingRepository.countUserBookingsInMonth(anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(1L);

        List<BookingResponse> results = bookingService.getUserBookings(1L);

        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("Return empty list when no bookings")
    void testGetBookings_EmptyList() {
        when(bookingRepository.findByUser_IdAndIsDeletedFalseOrderByStartTimeDesc(1L))
                .thenReturn(List.of());

        List<BookingResponse> results = bookingService.getUserBookings(1L);

        assertThat(results).isEmpty();
    }

    // ==================== HELPER ====================

    private Booking createMockBooking(Long id, String timeSlot) {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        Booking booking = new Booking();
        booking.setId(id);
        booking.setUser(testAccount);
        booking.setVehicle(testBike);
        booking.setGroup(testGroup);
        booking.setTimeSlot(timeSlot);
        booking.setStartTime(tomorrow.atTime(6, 0).atZone(ZoneId.systemDefault()).toInstant());
        booking.setStatus("REQUESTED");
        booking.setDeleted(false);
        booking.setCreatedAt(Instant.now());
        return booking;
    }
}