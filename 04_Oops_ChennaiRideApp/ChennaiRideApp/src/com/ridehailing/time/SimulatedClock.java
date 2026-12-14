package com.ridehailing.time;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
/** Deterministic mutable clock for repeatable simulations. */
public final class SimulatedClock {
 private LocalDateTime current;
 public SimulatedClock(LocalDateTime start){current=Objects.requireNonNull(start);}
 public LocalDateTime now(){return current;}
 public LocalDateTime advanceMinutes(long minutes){if(minutes<0)throw new IllegalArgumentException("Cannot move clock backwards");current=current.plusMinutes(minutes);return current;}
 public LocalDateTime advance(Duration duration){if(duration.isNegative())throw new IllegalArgumentException("Cannot move clock backwards");current=current.plus(duration);return current;}
 public void set(LocalDateTime time){if(time.isBefore(current))throw new IllegalArgumentException("Cannot move clock backwards");current=time;}
}
