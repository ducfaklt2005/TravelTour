package com.traveltour.traveltour2.config;

import com.traveltour.traveltour2.dto.booking.request.PassengerInfo;
import com.traveltour.traveltour2.dto.booking.request.PaymentRequest;
import com.traveltour.traveltour2.dto.booking.request.ReserveSeatsRequest;
import com.traveltour.traveltour2.dto.booking.request.UpdatePassengerRequest;
import com.traveltour.traveltour2.dto.booking.response.ReserveSeatsResponse;
import com.traveltour.traveltour2.entity.*;
import com.traveltour.traveltour2.repository.*;
import com.traveltour.traveltour2.service.BookingService;
import com.traveltour.traveltour2.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final LocationRepository locationRepository;
    private final DestinationRepository destinationRepository;
    private final TourRepository tourRepository;
    private final TourSlotRepository tourSlotRepository;
    private final SeatRepository seatRepository;
    private final PromotionRepository promotionRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final RedisService redisService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        User admin = createUserIfNotExists(
                "admin", "admin@traveltour.com", "Admin123@",
                "System Administrator", "0123456789", User.Role.ADMIN
        );
        User guide = createUserIfNotExists(
                "huongdanvien", "guide@traveltour.vn", "Guide123@",
                "Trần Minh Quân", "0908123456", User.Role.TOUR_GUIDE
        );
        User demoCustomer = createUserIfNotExists(
                "khachhang", "khachhang@traveltour.vn", "Travel123@",
                "Nguyễn Thảo Linh", "0912345678", User.Role.USER
        );

        seedSampleCatalog(admin);
        seedPromotionsIfMissing();
        seedSlotsAndSeatsForTours(guide);
        syncAvailableSeatsToRedis();
        seedSamplePaidBookingIfEmpty(demoCustomer);
    }

    private User createUserIfNotExists(
            String username, String email, String rawPassword,
            String fullName, String phone, User.Role role
    ) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User u = new User();
            u.setUsername(username);
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode(rawPassword));
            u.setFullName(fullName);
            u.setPhoneNumber(phone);
            u.setRole(role);
            u.setEnabled(true);
            u.setCreatedAt(LocalDateTime.now());
            u.setUpdatedAt(LocalDateTime.now());
            User saved = userRepository.save(u);
            log.info("Seeded default {} account: {}", role, username);
            return saved;
        });
    }

    private Category ensureCategory(String name, String description, String icon) {
        return categoryRepository.findAll().stream()
                .filter(c -> name.equalsIgnoreCase(c.getCategoryName()))
                .findFirst()
                .orElseGet(() -> categoryRepository.save(Category.builder()
                        .categoryName(name)
                        .description(description)
                        .icon(icon)
                        .isActive(true)
                        .build()));
    }

    private Location ensureLocation(String name, String city, String country, String address, String description) {
        return locationRepository.findAll().stream()
                .filter(l -> name.equalsIgnoreCase(l.getLocationName()))
                .findFirst()
                .orElseGet(() -> locationRepository.save(Location.builder()
                        .locationName(name)
                        .city(city)
                        .country(country)
                        .address(address)
                        .description(description)
                        .build()));
    }

    private Destination ensureDestination(
            String name, Location location, String description,
            String imageGallery, int score, String attractions
    ) {
        return destinationRepository.findAll().stream()
                .filter(d -> name.equalsIgnoreCase(d.getDestinationName()))
                .findFirst()
                .orElseGet(() -> destinationRepository.save(Destination.builder()
                        .destinationName(name)
                        .location(location)
                        .description(description)
                        .imageGallery(imageGallery)
                        .popularityScore(BigDecimal.valueOf(score))
                        .attractions(attractions)
                        .build()));
    }

    private void ensureTour(
            String tourName, Category cat, Destination dest, Location depLoc, User staff,
            String description, long price, int duration, int maxParticipant,
            LocalDate startDate, String images, String itinerary
    ) {
        boolean exists = tourRepository.findAll().stream()
                .anyMatch(t -> tourName.equalsIgnoreCase(t.getTourName()));
        if (exists) return;

        Tour tour = Tour.builder()
                .tourName(tourName)
                .category(cat)
                .destination(dest)
                .departureLocation(depLoc)
                .managedByStaff(staff)
                .description(description)
                .price(BigDecimal.valueOf(price))
                .duration(duration)
                .maxParticipant(maxParticipant)
                .startDate(startDate.atTime(7, 30))
                .endDate(startDate.plusDays(Math.max(1, duration - 1)).atTime(18, 0))
                .status("AVAILABLE")
                .images(images)
                .itinerary(itinerary)
                .build();
        tourRepository.save(tour);
        log.info("Seeded sample tour: {}", tourName);
    }

    private void seedSampleCatalog(User admin) {
        // 6 Categories
        Category cCruise = ensureCategory("Du thuyền & Vịnh biển", "Trải nghiệm nghỉ đêm trên du thuyền vịnh đá vôi và đảo ngọc.", "ship");
        Category cHeritage = ensureCategory("Di sản & Phố cổ", "Khám phá kiến trúc cổ, ẩm thực bản địa và làng nghề truyền thống.", "landmark");
        Category cHighland = ensureCategory("Tây Bắc & Săn mây", "Hành trình núi cao, ruộng bậc thang và bản làng vùng biên.", "mountain");
        Category cIsland = ensureCategory("Nghỉ dưỡng Biển đảo", "Vịnh biển nước trong, lặn ngắm san hô và nghỉ dưỡng boutique.", "waves");
        Category cEco = ensureCategory("Cao nguyên & Sinh thái", "Rừng thông sương mù, đồi chè và dòng sông di sản yên bình.", "trees");
        Category cRiver = ensureCategory("Sông nước Miền Tây", "Chợ nổi sáng sớm, rừng tràm sinh thái và miệt vườn Nam Bộ.", "compass");

        // 6 Locations
        Location lHanoi = ensureLocation("Nhà Hát Lớn Hà Nội", "Hà Nội", "Việt Nam", "Số 1 Tràng Tiền, Hoàn Kiếm", "Điểm đón khách trung tâm thủ đô.");
        Location lDanang = ensureLocation("Sân bay Quốc tế Đà Nẵng", "Đà Nẵng", "Việt Nam", "Quận Hải Châu, Đà Nẵng", "Cửa ngõ miền Trung.");
        Location lHcm = ensureLocation("Bến Bạch Đằng", "TP. Hồ Chí Minh", "Việt Nam", "Quận 1, TP. HCM", "Điểm khởi hành khu vực phía Nam.");
        Location lQuangNinh = ensureLocation("Cảng tàu Quốc tế Tuần Châu", "Hạ Long", "Việt Nam", "Đảo Tuần Châu, Quảng Ninh", "Cảng xuất bến du thuyền vịnh Hạ Long.");
        Location lNinhBinh = ensureLocation("Bến thuyền Tràng An", "Ninh Bình", "Việt Nam", "Hoa Lư, Ninh Bình", "Khu danh thắng Tràng An.");
        Location lDalat = ensureLocation("Quảng trường Lâm Viên", "Đà Lạt", "Việt Nam", "Phường 10, TP. Đà Lạt", "Trung tâm cao nguyên Lâm Đồng.");

        // 6 Destinations
        Destination dHalong = ensureDestination(
                "Vịnh Hạ Long — Lan Hạ", lQuangNinh,
                "Kỳ quan đá vôi giữa làn nước ngọc bích với hàng trăm hang động và vịnh kín yên bình.",
                "/images/hero-halong.jpg", 98, "Hang Sửng Sốt, Làng chài Cửa Vạn, Đảo Ti Tốp"
        );
        Destination dHoian = ensureDestination(
                "Phố cổ Hội An", lDanang,
                "Thương cảng di sản bên sông Thu Bồn rực ánh đèn lồng thủ công và nền ẩm thực tinh tế.",
                "/images/dest-hoian.jpg", 96, "Chùa Cầu, Sông Hoài thả hoa đăng, Làng gốm Thanh Hà"
        );
        Destination dSapa = ensureDestination(
                "Sa Pa & Mù Cang Chải", lHanoi,
                "Thung lũng mây phủ, ruộng bậc thang mùa lúa chín và sắc màu văn hóa H'Mông, Dao Đỏ.",
                "/images/dest-sapa.jpg", 95, "Đỉnh Fansipan, Bản Tả Van, Đèo Ô Quy Hồ"
        );
        Destination dPhuquoc = ensureDestination(
                "Đảo Ngọc Phú Quốc", lHcm,
                "Bờ cát mịn phía Nam đảo, làn nước xanh ngọc và những cầu tàu gỗ tĩnh lặng đón bình minh.",
                "/images/dest-phuquoc.jpg", 95, "Quần đảo An Thới, Bãi Sao, Làng chài Rạch Vẹm"
        );
        Destination dNinhBinh = ensureDestination(
                "Tràng An — Ninh Bình", lNinhBinh,
                "Quần thể danh thắng di sản thế giới với dòng sông xanh uốn lượn qua núi đá vôi và đồng lúa Tam Cốc.",
                "/images/dest-ninhbinh.jpg", 94, "Quần thể Tràng An, Hang Múa, Cố đô Hoa Lư"
        );
        Destination dDalat = ensureDestination(
                "Cao Nguyên Đà Lạt", lDalat,
                "Thành phố sương mù giữa rừng thông bạt ngàn, đồi chè Cầu Đất và không gian nghỉ dưỡng thư thái.",
                "/images/dest-dalat.jpg", 94, "Đồi chè Cầu Đất, Hồ Tuyền Lâm, Thung lũng Vàng"
        );

        // 10 Rich Vietnamese Sample Tours
        ensureTour(
                "Du thuyền Di sản Vịnh Hạ Long — Lan Hạ 3N2Đ", cCruise, dHalong, lHanoi, admin,
                "Lênh đênh trên du thuyền gỗ 5 sao qua những dãy núi đá vôi trầm mặc, chèo kayak khám phá hang Sáng Tối và thưởng thức hải sản tươi đánh bắt trong ngày.",
                5890000, 3, 18, LocalDate.of(2026, 12, 18),
                "[\"/images/hero-halong.jpg\",\"/images/dest-phuquoc.jpg\"]",
                "Ngày 1: Khởi hành từ Hà Nội đến Cảng Tuần Châu, lên du thuyền thưởng trà chiều và ngắm hoàng hôn trên boong tàu.\nNgày 2: Chèo kayak tại khu vực Ba Trái Đào, thăm làng chài cổ Việt Hải và lớp học nấu ăn buổi tối.\nNgày 3: Tập Thái Cực Quyền đón bình minh trên vịnh, khám phá hang Sáng Tối và trở về Hà Nội."
        );

        ensureTour(
                "Đêm Đèn Lồng Phố Cổ Hội An & Cù Lao Chàm 3N2Đ", cHeritage, dHoian, lDanang, admin,
                "Chậm nhịp giữa những mái ngói rêu phong bên sông Thu Bồn, đạp xe qua rừng dừa Bảy Mẫu và thưởng thức cao lầu, bánh vạc chuẩn vị phố Hội.",
                4250000, 3, 16, LocalDate.of(2026, 12, 22),
                "[\"/images/dest-hoian.jpg\",\"/images/dest-phuquoc.jpg\"]",
                "Ngày 1: Đón khách tại Đà Nẵng, nhận phòng boutique tại Hội An, dạo bộ Chùa Cầu và thả hoa đăng sông Hoài.\nNgày 2: Ca nô ra đảo Cù Lao Chàm lặn ngắm san hô, thưởng thức hải sản địa phương và nghỉ đêm tại phố cổ.\nNgày 3: Trải nghiệm làm đèn lồng thủ công cùng nghệ nhân và mua đặc sản trước khi ra sân bay."
        );

        ensureTour(
                "Săn Mây Sa Pa & Ruộng Bậc Thang Tả Van 3N2Đ", cHighland, dSapa, lHanoi, admin,
                "Hành trình qua những cung đèo mây phủ Tây Bắc, trekking nhẹ giữa thung lũng Mường Hoa và lưu trú tại ecolodge hướng thẳng dãy Hoàng Liên Sơn.",
                3950000, 3, 14, LocalDate.of(2026, 12, 26),
                "[\"/images/dest-sapa.jpg\",\"/images/hero-halong.jpg\"]",
                "Ngày 1: Xe limousine từ Hà Nội lên Sa Pa, tham quan bản Cát Cát và thưởng thức lẩu cá hồi bản địa.\nNgày 2: Chinh phục nóc nhà Đông Dương Fansipan buổi sáng, chiều trekking thung lũng Mường Hoa — Tả Van.\nNgày 3: Đón bình minh tại đèo Ô Quy Hồ, tắm lá thuốc Dao Đỏ và khởi hành về Hà Nội."
        );

        ensureTour(
                "Nghỉ Dưỡng Nam Đảo Phú Quốc & Bãi Sao 4N3Đ", cIsland, dPhuquoc, lHcm, admin,
                "Tận hưởng nhịp sống thư thả bên vịnh biển trong vắt, lặn ngắm san hô quần đảo An Thới và bữa tối hoàng hôn trên cầu tàu gỗ ven biển.",
                6490000, 4, 20, LocalDate.of(2027, 1, 5),
                "[\"/images/dest-phuquoc.jpg\",\"/images/dest-hoian.jpg\"]",
                "Ngày 1: Bay tới Phú Quốc, nhận phòng resort ven biển và dạo bộ ngắm hoàng hôn.\nNgày 2: Tour 3 đảo Nam Phú Quốc — Hòn Móng Tay, Hòn Gầm Ghì, Hòn Mây Rút và tiệc nướng trên bãi biển.\nNgày 3: Tham quan vườn tiêu, nhà thùng nước mắm truyền thống và tự do nghỉ dưỡng spa.\nNgày 4: Thưởng thức cà phê sáng bên cầu tàu gỗ và bay về TP. Hồ Chí Minh."
        );

        ensureTour(
                "Hành Trình Bắc Trung Bộ: Hà Nội — Hạ Long — Hội An 5N4Đ", cHeritage, dHoian, lHanoi, admin,
                "Tuyến di sản liên vùng kết nối trọn vẹn nét trầm mặc của vịnh Hạ Long và vẻ lãng mạn đèn lồng của phố cổ Hội An trong một chuyến đi tinh gọn.",
                9850000, 5, 15, LocalDate.of(2027, 1, 12),
                "[\"/images/hero-halong.jpg\",\"/images/dest-hoian.jpg\"]",
                "Ngày 1: Đón khách tại Hà Nội, khám phá 36 phố phường và ẩm thực đêm.\nNgày 2: Di chuyển xuống Vịnh Hạ Long, nhận cabin du thuyền và chèo kayak.\nNgày 3: Thăm hang Sửng Sốt, đáp chuyến bay chiều vào Đà Nẵng — Hội An.\nNgày 4: Trọn ngày khám phá phố cổ Hội An, rừng dừa Bảy Mẫu và ẩm thực miền Trung.\nNgày 5: Tự do mua sắm thủ công mỹ nghệ và kết thúc hành trình."
        );

        ensureTour(
                "Sông Nước Tràng An — Hang Múa — Bái Đính 2N1Đ", cEco, dNinhBinh, lHanoi, admin,
                "Ngồi thuyền nan lướt qua các hang động xuyên thủy ở Tràng An, chinh phục đỉnh Ngọa Long tại Hang Múa ngắm trọn cánh đồng lúa Tam Cốc và nghỉ dưỡng tại resort ven núi.",
                2390000, 2, 18, LocalDate.of(2027, 1, 16),
                "[\"/images/dest-ninhbinh.jpg\",\"/images/hero-halong.jpg\"]",
                "Ngày 1: Xuất phát từ Hà Nội đi Ninh Bình, tham quan Cố đô Hoa Lư, đi thuyền nan Tràng An và thưởng thức đặc sản cơm cháy dê núi.\nNgày 2: Săn bình minh trên đỉnh Hang Múa, viếng chùa Bái Đính và xe limousine đưa đoàn trở về Hà Nội."
        );

        ensureTour(
                "Đà Lạt Sương Mù: Rừng Thông, Săn Mây & Đồi Chè Cầu Đất 3N2Đ", cEco, dDalat, lHcm, admin,
                "Chạm vào buổi sáng se lạnh giữa biển mây Cầu Đất, thưởng thức cà phê rang xay tại nông trại, chèo SUP trên hồ Tuyền Lâm và nghỉ tại villa gỗ giữa đồi thông.",
                3650000, 3, 16, LocalDate.of(2027, 1, 20),
                "[\"/images/dest-dalat.jpg\",\"/images/dest-sapa.jpg\"]",
                "Ngày 1: Khởi hành đi Đà Lạt, nhận phòng villa rừng thông, dạo hồ Xuân Hương và thưởng thức lẩu gà lá é.\nNgày 2: Săn mây sớm tại đồi chè Cầu Đất, tham quan nông trại cà phê Arabica và chèo SUP chiều tại hồ Tuyền Lâm.\nNgày 3: Ghé thiền viện Trúc Lâm, mua đặc sản mứt dâu và khởi hành về TP. Hồ Chí Minh."
        );

        ensureTour(
                "Khám Phá Cố Đô Huế — Vịnh Lăng Cô — Phố Cổ Hội An 4N3Đ", cHeritage, dHoian, lDanang, admin,
                "Lần theo dấu ấn cung đình triều Nguyễn tại Đại Nội Huế, vượt đèo Hải Vân ngắm vịnh Lăng Cô xanh ngắt và kết thúc bằng đêm hoa đăng dịu dàng ở Hội An.",
                5190000, 4, 16, LocalDate.of(2027, 1, 25),
                "[\"/images/dest-hoian.jpg\",\"/images/dest-ninhbinh.jpg\"]",
                "Ngày 1: Đón đoàn tại Đà Nẵng, vượt đèo Hải Vân đến Huế, thưởng thức nhã nhạc cung đình trên sông Hương.\nNgày 2: Tham quan Đại Nội, chùa Thiên Mụ, lăng Khải Định và ẩm thực bánh bèo — bún bò Huế.\nNgày 3: Khởi hành về Lăng Cô tắm biển, chiều vào Hội An dạo phố cổ.\nNgày 4: Thăm làng rau Trà Quế và tiễn đoàn tại sân bay Đà Nẵng."
        );

        ensureTour(
                "Cần Thơ — Chợ Nổi Cái Răng — Rừng Tràm Trà Sư 3N2Đ", cRiver, dPhuquoc, lHcm, admin,
                "Hòa mình vào nhịp sống thương hồ lúc tờ mờ sáng trên chợ nổi Cái Răng, thưởng thức hủ tiếu ghe nóng hổi và len lỏi bằng xuồng ba lá giữa rừng tràm Trà Sư xanh mướt.",
                3290000, 3, 18, LocalDate.of(2027, 2, 2),
                "[\"/images/dest-ninhbinh.jpg\",\"/images/dest-phuquoc.jpg\"]",
                "Ngày 1: Từ TP. HCM xuôi về Cần Thơ, thăm nhà cổ Bình Thủy và dùng bữa tối trên du thuyền bến Ninh Kiều.\nNgày 2: Đi thuyền tham quan chợ nổi Cái Răng sáng sớm, di chuyển sang An Giang khám phá rừng tràm Trà Sư.\nNgày 3: Ghé miệt vườn trái cây miệt thứ, mua đặc sản bánh pía và trở về TP. HCM."
        );

        ensureTour(
                "Hà Giang — Đèo Mã Pí Lèng — Sông Nho Quế 4N3Đ", cHighland, dSapa, lHanoi, admin,
                "Chinh phục cao nguyên đá Đồng Văn hùng vĩ, đi thuyền ngắm hẻm vực Tu Sản trên dòng Nho Quế xanh ngọc và qua đêm tại homestay trình tường của người Lô Lô.",
                4890000, 4, 14, LocalDate.of(2027, 2, 8),
                "[\"/images/dest-sapa.jpg\",\"/images/dest-dalat.jpg\"]",
                "Ngày 1: Khởi hành từ Hà Nội lên Quản Bạ — Yên Minh, ngắm núi Đôi Cô Tiên và rừng thông.\nNgày 2: Thăm dinh thự Vua Mèo, cột cờ Lũng Cú và dạo phố cổ Đồng Văn buổi tối.\nNgày 3: Chinh phục đèo Mã Pí Lèng, đi thuyền trên sông Nho Quế qua hẻm Tu Sản.\nNgày 4: Tham quan chợ phiên vùng cao và xe đưa đoàn về lại Hà Nội."
        );
    }

    private void seedPromotionsIfMissing() {
        createPromotionIfMissing("LUHANH10", new BigDecimal("10.00"), 200);
        createPromotionIfMissing("HE2026", new BigDecimal("15.00"), 150);
        createPromotionIfMissing("VIP20", new BigDecimal("20.00"), 50);
        createPromotionIfMissing("KHAMPHA12", new BigDecimal("12.00"), 120);
    }

    private void createPromotionIfMissing(String code, BigDecimal percent, int limit) {
        if (promotionRepository.findByCode(code).isPresent()) return;
        Promotion promo = Promotion.builder()
                .code(code)
                .discountPercent(percent)
                .startDate(LocalDateTime.now().minusDays(2))
                .endDate(LocalDateTime.now().plusDays(180))
                .usageLimit(limit)
                .usageCount(0)
                .priority(1)
                .isStackable(false)
                .isActive(true)
                .build();
        promotionRepository.save(promo);
        log.info("Seeded promotion code {} ({}%)", code, percent);
    }

    private void seedSlotsAndSeatsForTours(User guide) {
        List<Tour> tours = tourRepository.findAll();
        for (Tour tour : tours) {
            List<TourSlot> existing = tourSlotRepository.findByTourId(tour.getId());
            if (!existing.isEmpty()) continue;

            int capacity = tour.getMaxParticipant() != null && tour.getMaxParticipant() > 0
                    ? tour.getMaxParticipant() : 16;
            int duration = tour.getDuration() != null && tour.getDuration() > 0
                    ? tour.getDuration() : 3;
            LocalDate baseDate = tour.getStartDate() != null
                    ? tour.getStartDate().toLocalDate()
                    : LocalDate.now().plusDays(10);

            for (int offset : new int[]{0, 14}) {
                LocalDateTime startDt = baseDate.plusDays(offset).atTime(7, 30);
                LocalDateTime endDt = startDt.plusDays(Math.max(1, duration - 1)).withHour(18).withMinute(0);

                TourSlot slot = TourSlot.builder()
                        .tour(tour)
                        .assignedGuide(guide)
                        .startDateTime(startDt)
                        .endDateTime(endDt)
                        .availableSeats(capacity)
                        .bookedSeats(0)
                        .status("AVAILABLE")
                        .build();
                slot = tourSlotRepository.save(slot);

                List<Seat> seats = new ArrayList<>();
                for (int i = 1; i <= capacity; i++) {
                    seats.add(Seat.builder()
                            .slot(slot)
                            .seatCode(String.format("SLOT-%d-SEAT-%03d", slot.getId(), i))
                            .seatNumber(i)
                            .status("AVAILABLE")
                            .build());
                }
                seatRepository.saveAll(seats);
                log.info("Created departure slot #{} ({} seats) for tour '{}'", slot.getId(), capacity, tour.getTourName());
            }
        }
    }

    private void syncAvailableSeatsToRedis() {
        List<TourSlot> slots = tourSlotRepository.findAll();
        for (TourSlot slot : slots) {
            List<Seat> available = seatRepository.findBySlotIdAndStatus(slot.getId(), "AVAILABLE");
            if (!available.isEmpty()) {
                Set<String> codes = new LinkedHashSet<>();
                for (Seat s : available) {
                    codes.add(s.getSeatCode());
                }
                redisService.clearSlotSeats(slot.getId());
                redisService.initializeSlotSeats(slot.getId(), codes);
            }
        }
    }

    private void seedSamplePaidBookingIfEmpty(User demoCustomer) {
        if (bookingRepository.count() > 0) return;
        List<TourSlot> slots = tourSlotRepository.findAll();
        if (slots.isEmpty()) return;

        try {
            TourSlot firstSlot = slots.get(0);
            ReserveSeatsResponse reserved = bookingService.reserveSeats(
                    new ReserveSeatsRequest(firstSlot.getId(), 2, "LUHANH10"),
                    demoCustomer
            );

            List<PassengerInfo> passengers = new ArrayList<>();
            if (reserved.getReservedSeats().size() >= 2) {
                passengers.add(new PassengerInfo(
                        reserved.getReservedSeats().get(0).getDetailId(),
                        "Nguyễn Thảo Linh", "khachhang@traveltour.vn", "0912345678",
                        28, "FEMALE", "Phòng hướng vịnh"
                ));
                passengers.add(new PassengerInfo(
                        reserved.getReservedSeats().get(1).getDetailId(),
                        "Phạm Hoàng Nam", "hoangnam@traveltour.vn", "0918765432",
                        30, "MALE", "Ăn chay buổi sáng"
                ));
                bookingService.updatePassengerInfo(
                        reserved.getBookingId(),
                        new UpdatePassengerRequest(passengers),
                        demoCustomer
                );
            }

            bookingService.processPayment(
                    reserved.getBookingId(),
                    new PaymentRequest("VNPAY", "Thanh toán mẫu qua VNPay QR"),
                    demoCustomer
            );
            log.info("Seeded sample PAID booking #{} with invoice & 2 e-tickets for user {}",
                    reserved.getBookingId(), demoCustomer.getUsername());
        } catch (Exception e) {
            log.warn("Skipped seeding sample booking: {}", e.getMessage());
        }
    }
}
