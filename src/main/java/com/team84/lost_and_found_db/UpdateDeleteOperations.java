package com.team84.lost_and_found_db;

import com.team84.lost_and_found_db.entity.Claim;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.Set;

/**
 * Bonus Task 2: update and delete operations implemented with EntityManager.
 *
 * <p>Run from the command line with the argument {@code update <claimId> <status>}
 * or {@code delete <claimId>}.</p>
 */
public final class UpdateDeleteOperations {

    private static final Set<String> CLAIM_STATUSES =
            Set.of("pending", "approved", "rejected");

    private UpdateDeleteOperations() {
    }

    /**
     * Updates the status of an existing claim.
     *
     * @return the managed claim after the update has been committed
     * @throws IllegalArgumentException if the claim does not exist or the status is invalid
     */
    public static Claim updateClaimStatus(EntityManager em, int claimId, String newStatus) {
        if (!CLAIM_STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException(
                    "Invalid claim status: " + newStatus + ". Expected one of " + CLAIM_STATUSES);
        }

        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Claim claim = em.find(Claim.class, claimId);
            if (claim == null) {
                throw new IllegalArgumentException("Claim " + claimId + " does not exist");
            }
            claim.setStatus(newStatus);
            tx.commit();
            return claim;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Deletes an existing claim.
     *
     * @return {@code true} when a row was deleted, {@code false} when it did not exist
     */
    public static boolean deleteClaim(EntityManager em, int claimId) {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Claim claim = em.find(Claim.class, claimId);
            if (claim == null) {
                tx.commit();
                return false;
            }
            em.remove(claim);
            tx.commit();
            return true;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            return;
        }

        String operation = args[0].toLowerCase();
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("LostAndFoundPU");
             EntityManager em = emf.createEntityManager()) {

            switch (operation) {
                case "update" -> {
                    if (args.length != 3) {
                        printUsage();
                        return;
                    }
                    int claimId = Integer.parseInt(args[1]);
                    Claim claim = updateClaimStatus(em, claimId, args[2]);
                    System.out.printf("Claim %d updated to status '%s'.%n",
                            claim.getClaimId(), claim.getStatus());
                }
                case "delete" -> {
                    int claimId = Integer.parseInt(args[1]);
                    boolean deleted = deleteClaim(em, claimId);
                    System.out.printf("Claim %d %s.%n",
                            claimId, deleted ? "deleted" : "was not found");
                }
                default -> printUsage();
            }
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  update <claimId> <pending|approved|rejected>");
        System.out.println("  delete <claimId>");
    }
}
