
package com.ridehailing.service;

import java.util.*;

import com.ridehailing.model.ride.RideRating;
import com.ridehailing.model.user.User;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.ride.Ride;

public class RatingService {

    private final List<RideRating> ratings =
            new ArrayList<>();

    private final Set<String> ratingKeys =
            new HashSet<>();

    public void rateUser(
            User ratedUser,
            String rideId,
            String ratedByUserId,
            int stars,
            String feedback) {

        Objects.requireNonNull(ratedUser);

        String key = rideId + ":" + ratedByUserId;

        if (ratingKeys.contains(key)) {
            throw new IllegalStateException(
                    "User has already rated this ride");
        }

        RideRating rating = new RideRating(
                rideId,
                ratedByUserId,
                ratedUser.getId(),
                stars,
                feedback);

        ratings.add(rating);
        ratingKeys.add(key);

        ratedUser.receiveRating(rating.getStars());
    }


    /** Rates only the other participant of a completed ride; each side may rate once. */
    public void rateCompletedRide(Ride ride, User ratedUser, User ratedBy, int stars, String feedback) {
        Objects.requireNonNull(ride); Objects.requireNonNull(ratedUser); Objects.requireNonNull(ratedBy);
        if (!ride.isCompleted()) throw new IllegalStateException("Only completed rides can be rated");
        boolean validPair = (ride.getCustomer().equals(ratedBy) && ride.getCaptain().equals(ratedUser))
                || (ride.getCaptain().equals(ratedBy) && ride.getCustomer().equals(ratedUser));
        if (!validPair) throw new IllegalArgumentException("Only ride participants can rate each other");
        rateUser(ratedUser, ride.getRideId(), ratedBy.getId(), stars, feedback);
    }

    public List<Captain> leaderboard(java.util.Collection<Captain> captains) {
        return captains.stream().sorted(Comparator.comparingDouble(Captain::getAverageRating).reversed()
                .thenComparing(Comparator.comparingInt(Captain::getRatingCount).reversed())
                .thenComparing(Captain::getId)).toList();
    }

    public List<Captain> flaggedCaptains(java.util.Collection<Captain> captains) {
        return captains.stream().filter(Captain::isFlagged).toList();
    }

    public List<RideRating> getAllRatings() {
        return Collections.unmodifiableList(ratings);
    }

    public List<RideRating> getRatingsForUser(
            String userId) {

        return ratings.stream()
                .filter(r -> r.getRatedUserId().equals(userId))
                .toList();
    }

    public int getRatingCount() {
        return ratings.size();
    }
}
