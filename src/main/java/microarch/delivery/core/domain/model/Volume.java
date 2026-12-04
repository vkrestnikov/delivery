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
public final class Volume extends ValueObject<Volume> {
    @Column(name = "volume")
    private final int volume;

    public static Result<Volume, Error> create(int volume) {
        var err = Guard.againstLessOrEqual(volume, 0, "volume");
        if (err != null)
            return Result.failure(err);

        return Result.success(new Volume(volume));
    }

    public static Volume mustCreate(int volume) {
        return create(volume).getValueOrThrow();
    }

    @Override
    protected Iterable<Object> equalityComponents() {
        return List.of(this.volume);
    }
}