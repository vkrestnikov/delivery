package microarch.delivery.core.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import libs.ddd.ValueObject;
import libs.errs.Error;
import libs.errs.Guard;
import libs.errs.Result;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Embeddable
@Getter
@NoArgsConstructor(force = true, access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class Volume extends ValueObject<Volume> implements Comparable<Volume> {
    @Column(name = "volume")
    private final int volume;

    public static Result<Volume, Error> create(int volume) {
        var err = Guard.againstLessThan(volume, 0, "volume");
        if (err != null)
            return Result.failure(err);

        return Result.success(new Volume(volume));
    }

    public static Volume mustCreate(int volume) {
        return create(volume).getValueOrThrow();
    }

    @Override
    public int compareTo(Volume other) {
        return Integer.compare(this.volume, other.volume);
    }

    public Result<Volume, Error> add(Volume volume, Volume maxVolume) {
        int newVolume = this.volume + volume.getVolume();
        if (newVolume > maxVolume.getVolume()) {
            return Result.failure(Errors.volumeTooMuch());
        }
        return Volume.create(newVolume);
    }

    public Result<Volume, Error> remove(Volume volume) {
        int newVolume = this.volume - volume.getVolume();
        return Volume.create(newVolume);
    }

    @Override
    protected Iterable<Object> equalityComponents() {
        return List.of(this.volume);
    }

    public static class Errors {
        public static Error volumeTooMuch() {
            return Error.of("volume.too.much.",
                    "Слишком большая нагрузка");
        }
    }
}