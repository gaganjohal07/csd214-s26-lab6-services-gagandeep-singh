package bookstore.services;

import bookstore.entities.ProductEntity;
import bookstore.entities.PublicationEntity;
import bookstore.entities.TicketEntity;
import bookstore.entities.VehiclePartEntity;
import bookstore.repositories.IRepository;

public class StorefrontTransactionService {

    private final IRepository<ProductEntity> repository;

    public StorefrontTransactionService(
            IRepository<ProductEntity> repository
    ) {
        this.repository = repository;
    }

    public String processFulfillment(Long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        ProductEntity entity = repository.findById(id);

        if (entity == null) {
            throw new IllegalArgumentException("Product not found");
        }

        if (!(entity instanceof PublicationEntity publication)) {
            throw new IllegalArgumentException(
                    "This product does not contain stock inventory"
            );
        }

        if (publication.getCopies() < quantity) {
            throw new IllegalStateException(
                    "Insufficient inventory to fulfill order"
            );
        }

        publication.setCopies(
                publication.getCopies() - quantity
        );

        repository.save(publication);

        return "Order fulfilled successfully. Remaining inventory: "
                + publication.getCopies();
    }

    public double calculateBulkDiscount(
            Long id,
            int orderQuantity
    ) {
        if (orderQuantity <= 0) {
            throw new IllegalArgumentException(
                    "Order quantity must be greater than zero"
            );
        }

        ProductEntity entity = repository.findById(id);

        if (entity == null) {
            throw new IllegalArgumentException("Product not found");
        }

        double unitPrice;

        if (entity instanceof PublicationEntity publication) {
            unitPrice = publication.getPrice();
        } else if (entity instanceof VehiclePartEntity vehiclePart) {
            unitPrice = vehiclePart.getPrice();
        } else if (entity instanceof TicketEntity ticket) {
            unitPrice = ticket.getPrice();
        } else {
            throw new IllegalArgumentException(
                    "This product does not have a supported price"
            );
        }

        double discountRate = 0.0;

        if (orderQuantity >= 10) {
            discountRate = 0.20;
        } else if (orderQuantity >= 5) {
            discountRate = 0.10;
        }

        double subtotal = unitPrice * orderQuantity;
        double finalTotal = subtotal * (1.0 - discountRate);

        return Math.round(finalTotal * 100.0) / 100.0;
    }
}