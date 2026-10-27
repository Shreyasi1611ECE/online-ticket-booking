package com.tickethub.bookingservice.repository;

import com.tickethub.bookingservice.entity.Show;
import com.tickethub.bookingservice.entity.ShowStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class ShowSpecifications {

    private ShowSpecifications() {
    }

    public static Specification<Show> hasEventId(Long eventId) {
        return (root, query, cb) ->
                eventId == null ? null :
                        cb.equal(root.get("event").get("id"), eventId);
    }

    public static Specification<Show> hasVenueId(Long venueId) {
        return (root, query, cb) ->
                venueId == null ? null :
                        cb.equal(root.get("venue").get("id"), venueId);
    }

    public static Specification<Show> hasStatus(ShowStatus status) {
        return (root, query, cb) ->
                status == null ? null :
                        cb.equal(root.get("status"), status);
    }

    public static Specification<Show> startsAfterOrAt(
            LocalDateTime from) {
        return (root, query, cb) ->
                from == null ? null :
                        cb.greaterThanOrEqualTo(
                                root.get("startTime"), from);
    }

    public static Specification<Show> startsBefore(
            LocalDateTime to) {
        return (root, query, cb) ->
                to == null ? null :
                        cb.lessThan(root.get("startTime"), to);
    }
}