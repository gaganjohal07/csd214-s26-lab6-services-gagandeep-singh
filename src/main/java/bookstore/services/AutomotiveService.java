package bookstore.services;

import bookstore.entities.BatteryEntity;
import bookstore.entities.ProductEntity;
import bookstore.entities.TireEntity;
import bookstore.repositories.IRepository;

public class AutomotiveService {

    private final IRepository<ProductEntity> repository;

    public AutomotiveService(
            IRepository<ProductEntity> repository
    ) {
        this.repository = repository;
    }

    public boolean isBatteryCompatible(
            Long batteryId,
            int requiredColdCrankingAmps
    ) {
        if (requiredColdCrankingAmps <= 0) {
            throw new IllegalArgumentException(
                    "Required CCA must be greater than zero"
            );
        }

        ProductEntity entity = repository.findById(batteryId);

        if (entity == null) {
            throw new IllegalArgumentException("Product not found");
        }

        if (!(entity instanceof BatteryEntity battery)) {
            throw new IllegalArgumentException(
                    "Selected product is not a battery"
            );
        }

        return battery.getColdCrankingAmps()
                >= requiredColdCrankingAmps;
    }

    public double calculateTireEnvironmentalFee(Long tireId) {
        ProductEntity entity = repository.findById(tireId);

        if (entity == null) {
            throw new IllegalArgumentException("Product not found");
        }

        if (!(entity instanceof TireEntity tire)) {
            throw new IllegalArgumentException(
                    "Selected product is not a tire"
            );
        }

        double diameterFee = tire.getDiameter() * 0.75;
        double recyclingFee = tire.getPrice() * 0.02;

        double finalFee = diameterFee + recyclingFee;

        return Math.round(finalFee * 100.0) / 100.0;
    }
}
