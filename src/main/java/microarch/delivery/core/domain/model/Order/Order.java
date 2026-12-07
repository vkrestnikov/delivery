package microarch.delivery.core.domain.model.Order;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import libs.ddd.Aggregate;
import libs.errs.Error;
import libs.errs.Guard;
import libs.errs.Result;
import libs.errs.UnitResult;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import microarch.basket.core.domain.model.Price;
import microarch.basket.core.domain.model.Quantity;
import microarch.basket.core.domain.model.Weight;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "goods")
@Getter
@NoArgsConstructor(force = true, access = AccessLevel.PROTECTED)
public final class Order extends Aggregate<UUID> {
    public static final Good BREAD = new Good(UUID.fromString("ec85ceee-f186-4e9c-a4dd-2929e69e586c"), "Хлеб",
            "Описание хлеба", Price.mustCreate(BigDecimal.valueOf(100)),
            Quantity.mustCreate(10), Weight.mustCreate(6));

    public static final Good MILK = new Good(UUID.fromString("e8cb8a0b-d302-485a-801c-5fb50aced4d5"), "Молоко",
            "Описание молока", Price.mustCreate(BigDecimal.valueOf(200)),
            Quantity.mustCreate(10), Weight.mustCreate(9));

    public static final Good EGGS = new Good(UUID.fromString("a1d48be9-4c98-4371-97c0-064bde03874e"), "Яйца",
            "Описание яиц", Price.mustCreate(BigDecimal.valueOf(300)), Quantity.mustCreate(10),
            Weight.mustCreate(8));

    public static final Good SAUSAGE = new Good(UUID.fromString("34b1e64a-6471-44a0-8c4a-e5d21584a76c"), "Колбаса",
            "Описание колбасы", Price.mustCreate(BigDecimal.valueOf(400)),
            Quantity.mustCreate(10), Weight.mustCreate(4));

    public static final Good COFFEE = new Good(UUID.fromString("292dc3c5-2bdd-4e0c-bd75-c5e8b07a8792"), "Кофе",
            "Описание кофе", Price.mustCreate(BigDecimal.valueOf(500)),
            Quantity.mustCreate(10), Weight.mustCreate(7));

    public static final Good SUGAR = new Good(UUID.fromString("a3fcc8e1-d2a3-4bd6-9421-c82019e21c2d"), "Сахар",
            "Описание сахара", Price.mustCreate(BigDecimal.valueOf(600)),
            Quantity.mustCreate(10), Weight.mustCreate(1));

    public static final Good GUM = new Good(UUID.fromString("3ecc7f05-7081-4155-9ca1-a3e371faa661"), "Жвачка",
            "Промо товар", Price.mustCreate(BigDecimal.valueOf(1)), Quantity.mustCreate(10),
            Weight.mustCreate(1));

    public static final Good CANDY = new Good(UUID.fromString("67dda004-f324-4868-af9a-88f77d1d28fc"), "Конфета",
            "Промо товар", Price.mustCreate(BigDecimal.valueOf(1)), Quantity.mustCreate(10),
            Weight.mustCreate(1));

    public static final Good SNACK = new Good(UUID.fromString("5399a4c3-8b32-418a-b477-cedb6be815d0"), "Перекус",
            "Промо товар", Price.mustCreate(BigDecimal.valueOf(1)), Quantity.mustCreate(10),
            Weight.mustCreate(1));

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "price")
    private Price price;

    @Embedded
    private Quantity quantity;

    @Embedded
    private Weight weight;

    private int purchaseCount;

    private Order(UUID id, String title, String description, Price price, Quantity quantity, Weight weight) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.weight = weight;
    }

    public static Result<Good, Error> create(String title, String description, Price price, Quantity quantity,
            Weight weight) {
        Objects.requireNonNull(price, "price");
        Objects.requireNonNull(quantity, "quantity");
        Objects.requireNonNull(weight, "weight");
        var err = Guard.combine(
                Guard.againstNullOrEmpty(title, "title"),
                Guard.againstNullOrEmpty(description, "description"));
        if (err != null)
            return Result.failure(err);

        var good = new Good(UUID.randomUUID(), title, description, price, quantity, weight);
        return Result.success(good);
    }

    public static Good mustCreate(String title, String description, Price price, Quantity quantity,
                                      Weight weight) {
        return create(title, description, price, quantity, weight).getValueOrThrow();
    }

    public void changeStocks(Quantity quantity) {
        Objects.requireNonNull(quantity, "quantity");

        this.quantity = quantity;
    }

    public UnitResult<Error> decreaseStock(Quantity quantity) {
        Objects.requireNonNull(quantity, "quantity");

        if (this.quantity.isLessThan(quantity)) {
            return UnitResult.failure(
                    Errors.notEnoughStock(this.quantity.getValue(), quantity.getValue())
            );
        }
        this.quantity = this.quantity.subtract(quantity).getValueOrThrow();
        return UnitResult.success();
    }

    public void registerPurchase(Quantity quantity) {
        Objects.requireNonNull(quantity, "quantity");

        this.purchaseCount = quantity.getValue();
    }

    public static final class Errors {

        public static Error notEnoughStock(int available, int requested) {
            return Error.of(
                    "good.not.enough.stock",
                    "Товара недостаточно. Доступно: " + available + ", Запрошено: " + requested
            );
        }
    }
}