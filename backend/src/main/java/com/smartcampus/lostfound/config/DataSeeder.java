package com.smartcampus.lostfound.config;

import com.smartcampus.lostfound.model.Category;
import com.smartcampus.lostfound.model.Item;
import com.smartcampus.lostfound.model.ItemStatus;
import com.smartcampus.lostfound.model.ItemType;
import com.smartcampus.lostfound.model.Role;
import com.smartcampus.lostfound.model.User;
import com.smartcampus.lostfound.repository.ItemRepository;
import com.smartcampus.lostfound.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Runs once when the backend starts:
 * 1. creates the first ADMIN account if there is none
 * 2. (optional, app.seed-demo-data=true) fills an empty database with demo users and reports
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final boolean seedDemoData;

    public DataSeeder(UserRepository userRepository, ItemRepository itemRepository, PasswordEncoder passwordEncoder,
                      @Value("${app.admin.email}") String adminEmail,
                      @Value("${app.admin.password}") String adminPassword,
                      @Value("${app.seed-demo-data}") boolean seedDemoData) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.seedDemoData = seedDemoData;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByRole(Role.ADMIN)) {
            userRepository.save(new User("Campus Administrator", adminEmail.toLowerCase(),
                    passwordEncoder.encode(adminPassword), Role.ADMIN));
            log.info("Created admin account {}", adminEmail);
        }

        if (seedDemoData && itemRepository.count() == 0) {
            seedDemoReports();
            log.info("Inserted demo users and reports");
        }
    }

    private void seedDemoReports() {
        User anna = userRepository.findByEmailIgnoreCase("anna@campus.lv").orElseGet(() -> userRepository.save(
                new User("Anna Berzina", "anna@campus.lv", passwordEncoder.encode("Student@123"), Role.USER)));
        User janis = userRepository.findByEmailIgnoreCase("janis@campus.lv").orElseGet(() -> userRepository.save(
                new User("Janis Ozols", "janis@campus.lv", passwordEncoder.encode("Student@123"), Role.USER)));
        LocalDate today = LocalDate.now();

        // A LOST + FOUND pair that the matching algorithm should connect (high score)
        save(anna, ItemType.LOST, "Black Samsung Galaxy phone",
                "Black Samsung Galaxy with a cracked screen protector and a blue phone case.",
                Category.PHONE, "Main Library, 2nd floor", today.minusDays(2), true);
        save(janis, ItemType.FOUND, "Samsung phone with blue case",
                "Found a black Samsung phone in a blue case on a reading table. Screen protector is cracked.",
                Category.PHONE, "Main Library, reading hall", today.minusDays(1), true);

        // Another pair: student ID card
        save(janis, ItemType.LOST, "Student ID card - Janis Ozols",
                "RTU student ID card in a transparent holder with a red lanyard.",
                Category.ID_CARD, "Student Canteen", today.minusDays(4), true);
        save(anna, ItemType.FOUND, "ID card with red lanyard",
                "Student ID card in a transparent holder, red lanyard. Left at the canteen cashier.",
                Category.ID_CARD, "Student Canteen", today.minusDays(3), true);

        // Unrelated open reports
        save(anna, ItemType.LOST, "Grey Dell laptop charger",
                "65W Dell laptop charger with a grey cable, probably left after the lecture.",
                Category.ELECTRONICS, "Lecture Hall A", today.minusDays(6), true);
        save(janis, ItemType.FOUND, "Set of keys with a Riga keychain",
                "Three keys on a metal ring with a small Riga souvenir keychain.",
                Category.KEYS, "Main Entrance", today.minusDays(1), true);
        save(anna, ItemType.LOST, "Blue Nike backpack",
                "Blue Nike backpack with notebooks and a calculator inside.",
                Category.BAG, "Sports Hall", today.minusDays(8), true);
        save(janis, ItemType.FOUND, "Calculus textbook",
                "Thomas' Calculus textbook, name written on the first page is hard to read.",
                Category.BOOK, "Computer Lab 3", today.minusDays(5), true);

        // One report waiting for admin verification (to demo the admin panel)
        save(anna, ItemType.FOUND, "Brown leather wallet",
                "Brown leather wallet with some coins and a bus card, no ID inside.",
                Category.WALLET, "Parking Area", today, false);
    }

    private void save(User reporter, ItemType type, String title, String description, Category category,
                      String location, LocalDate date, boolean verified) {
        Item item = new Item();
        item.setReporter(reporter);
        item.setType(type);
        item.setTitle(title);
        item.setDescription(description);
        item.setCategory(category);
        item.setLocation(location);
        item.setEventDate(date);
        item.setStatus(ItemStatus.initialFor(type));
        item.setVerified(verified);
        itemRepository.save(item);
    }
}
