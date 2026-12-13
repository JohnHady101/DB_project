package com.team84.lost_and_found_db;

import com.team84.lost_and_found_db.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDate;

public class Lost_and_found_db {

    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("LostAndFoundPU");
             EntityManager em = emf.createEntityManager()) {

            Long userCount = em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();

            if (userCount == 0) {
                em.getTransaction().begin();

                // 1. إدخال 2 مستخدمين (users)
                User user1 = new User(
                        "Ahmed", "Mohamed", "Arafa",
                        "ahmed.arafa@example.com", "01011112222", "Male",
                        LocalDate.of(2007, 6, 8), "Cairo", "Abbassia St", "11566"
                );
                User user2 = new User(
                        "Sara", "Ali", "Hassan",
                        "sara.hassan@example.com", "01033334444", "Female",
                        LocalDate.of(2006, 11, 15), "Giza", "Dokki St", "12611"
                );
                em.persist(user1);
                em.persist(user2);

                // 2. إدخال 2 مواقع (location)
                Location loc1 = new Location("Cairo", "Khalifa El-Maamon St", "Ain Shams University Main Gate");
                Location loc2 = new Location("Cairo", "El-Tahrir St", "Faculty of Computer and Information");
                em.persist(loc1);
                em.persist(loc2);

                // 3. إدخال 2 أغراض مفقودة/موجودة (item) مع مصفوفة الألوان (Array)
                Item item1 = new Item(
                        "Backpack",
                        new String[]{"Black", "Grey"},
                        "found",
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 2),
                        loc1,
                        loc2
                );
                Item item2 = new Item(
                        "Wallet",
                        new String[]{"Dark Brown"},
                        "open",
                        LocalDate.of(2026, 12, 3),
                        null,
                        loc2,
                        loc2
                );
                em.persist(item1);
                em.persist(item2);

                // إجبار Hibernate على توليد الـ IDs قبل إنشاء الـ Composite PK
                em.flush();

                // 4. إدخال 2 بلاغات (report - Composite PK)
                Report report1 = new Report(user1, item1, "lost", LocalDate.of(2026, 12, 1));
                Report report2 = new Report(user2, item1, "found", LocalDate.of(2026, 12, 2));
                em.persist(report1);
                em.persist(report2);

                // 5. إدخال 2 مطالبات استلام (claim)
                Claim claim1 = new Claim(
                        user1, item1, loc2, LocalDate.of(2026, 12, 3),
                        "approved", "Contains student ID card and laptop charger"
                );
                Claim claim2 = new Claim(
                        user2, item2, loc1, LocalDate.of(2026, 12, 4),
                        "pending", "Leather wallet with national ID inside"
                );
                em.persist(claim1);
                em.persist(claim2);

                em.getTransaction().commit();
                System.out.println("Data seeding completed: 2 records inserted into every table!");
            } else {
                System.out.println("Database already seeded!");
            }
        }
    }
}