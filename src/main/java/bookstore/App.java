package bookstore;

import bookstore.entities.*;
import bookstore.pojos.*;
import bookstore.repositories.IRepository;
import bookstore.services.AutomotiveService;
import bookstore.services.StorefrontTransactionService;
import com.github.javafaker.Faker;

import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class App {

    private final IRepository<ProductEntity> repository;
    private final StorefrontTransactionService storefrontService;
    private final AutomotiveService automotiveService;

    private final CashTill cashTill = new CashTill();
    private final Scanner input = new Scanner(System.in);

    public App(
            IRepository<ProductEntity> repository,
            StorefrontTransactionService storefrontService,
            AutomotiveService automotiveService
    ) {
        this.repository = repository;
        this.storefrontService = storefrontService;
        this.automotiveService = automotiveService;
    }

    public void run() {
        populate();

        int choice = 0;

        while (choice != 99) {
            System.out.println("\n***********************");
            System.out.println(" 1. Add Items");
            System.out.println(" 2. Edit Items");
            System.out.println(" 3. Delete Items");
            System.out.println(" 4. Sell Item");
            System.out.println(" 5. List Items");
            System.out.println(" 6. Process Fulfillment");
            System.out.println(" 7. Calculate Bulk Discount");
            System.out.println(" 8. Check Battery Compatibility");
            System.out.println(" 9. Calculate Tire Environmental Fee");
            System.out.println("99. Quit");
            System.out.println("***********************");
            System.out.print("Enter choice: ");

            try {
                String line = input.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                choice = Integer.parseInt(line.trim());

            } catch (NumberFormatException exception) {
                System.out.println("Invalid input.");
                choice = 0;
            }

            try {
                switch (choice) {
                    case 1:
                        addItem();
                        break;

                    case 2:
                        editItem();
                        break;

                    case 3:
                        deleteItem();
                        break;

                    case 4:
                        sellItem();
                        break;

                    case 5:
                        listAny();
                        break;

                    case 6:
                        processFulfillment();
                        break;

                    case 7:
                        calculateBulkDiscount();
                        break;

                    case 8:
                        checkBatteryCompatibility();
                        break;

                    case 9:
                        calculateTireEnvironmentalFee();
                        break;

                    case 99:
                        System.out.println("Closing application.");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                        break;
                }

            } catch (IllegalArgumentException
                     | IllegalStateException exception) {

                System.out.println(
                        "Unable to complete operation: "
                                + exception.getMessage()
                );
            }
        }
    }

    public void shutdown() {
        repository.close();
    }

    public void addItem() {

        int choice = 0;

        while (choice != 99) {

            System.out.println("\nAdd an item\n");
            System.out.println("1. Add Book");
            System.out.println("2. Add Magazine");
            System.out.println("3. Add DiscMag");
            System.out.println("4. Add Ticket");
            System.out.println("5. Add Tire");
            System.out.println("6. Add Battery");
            System.out.println("99. Exit");
            System.out.print("Enter choice: ");

            try {
                String line = input.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                choice = Integer.parseInt(line.trim());

            } catch (NumberFormatException exception) {
                choice = 0;
            }

            if (choice == 99) {
                return;
            }

            Editable item;

            switch (choice) {
                case 1:
                    item = new Book();
                    break;

                case 2:
                    item = new Magazine();
                    break;

                case 3:
                    item = new DiscMag();
                    break;

                case 4:
                    item = new Ticket();
                    break;

                case 5:
                    item = new Tire();
                    break;

                case 6:
                    item = new Battery();
                    break;

                default:
                    System.out.println("Invalid selection.");
                    continue;
            }

            item.initialize(input);
            saveToDb(item);
        }
    }

    private void saveToDb(Editable item) {

        ProductEntity entity = null;

        if (item instanceof Book book) {
            entity = book.toEntity();

        } else if (item instanceof DiscMag discMag) {
            entity = discMag.toEntity();

        } else if (item instanceof Magazine magazine) {
            entity = magazine.toEntity();

        } else if (item instanceof Ticket ticket) {
            entity = ticket.toEntity();

        } else if (item instanceof Battery battery) {
            entity = battery.toEntity();

        } else if (item instanceof Tire tire) {
            entity = tire.toEntity();
        }

        if (entity != null) {
            repository.save(entity);
            System.out.println("Successfully saved.");
        }
    }

    public void listAny() {

        int choice = 0;

        while (choice != 99) {

            System.out.println("\nAll Items");
            System.out.println("-----------");
            System.out.println("1. All Products");
            System.out.println("2. Books");
            System.out.println("3. Magazines");
            System.out.println("4. DiscMags");
            System.out.println("5. Tickets");
            System.out.println("6. Tires");
            System.out.println("7. Batteries");
            System.out.println("99. Exit");
            System.out.print("Enter choice: ");

            try {
                String line = input.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                choice = Integer.parseInt(line.trim());

            } catch (NumberFormatException exception) {
                choice = 0;
            }

            if (choice == 99) {
                return;
            }

            Class<? extends ProductEntity> filterClass;

            switch (choice) {
                case 1:
                    filterClass = ProductEntity.class;
                    break;

                case 2:
                    filterClass = BookEntity.class;
                    break;

                case 3:
                    filterClass = MagazineEntity.class;
                    break;

                case 4:
                    filterClass = DiscMagEntity.class;
                    break;

                case 5:
                    filterClass = TicketEntity.class;
                    break;

                case 6:
                    filterClass = TireEntity.class;
                    break;

                case 7:
                    filterClass = BatteryEntity.class;
                    break;

                default:
                    System.out.println("Invalid choice.");
                    continue;
            }

            List<ProductEntity> dbEntities = repository.findAll();

            for (ProductEntity entity : dbEntities) {

                if (!filterClass.isInstance(entity)) {
                    continue;
                }

                if (filterClass == MagazineEntity.class
                        && entity instanceof DiscMagEntity) {
                    continue;
                }

                System.out.print(
                        "Database ID: " + entity.getId() + " | "
                );

                printEntityAsDto(entity);
            }
        }
    }

    private void printEntityAsDto(ProductEntity entity) {

        if (entity instanceof BookEntity bookEntity) {
            System.out.println(Book.fromEntity(bookEntity));

        } else if (entity instanceof DiscMagEntity discMagEntity) {
            System.out.println(DiscMag.fromEntity(discMagEntity));

        } else if (entity instanceof MagazineEntity magazineEntity) {
            System.out.println(Magazine.fromEntity(magazineEntity));

        } else if (entity instanceof TicketEntity ticketEntity) {
            System.out.println(Ticket.fromEntity(ticketEntity));

        } else if (entity instanceof BatteryEntity batteryEntity) {
            System.out.println(Battery.fromEntity(batteryEntity));

        } else if (entity instanceof TireEntity tireEntity) {
            System.out.println(Tire.fromEntity(tireEntity));
        }
    }

    private void listAllItemsWithIndexes() {

        List<ProductEntity> entities = repository.findAll();

        if (entities.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        for (int index = 0; index < entities.size(); index++) {
            ProductEntity entity = entities.get(index);

            System.out.print(
                    index
                            + ". Database ID: "
                            + entity.getId()
                            + " | "
            );

            printEntityAsDto(entity);
        }
    }

    public void editItem() {

        List<ProductEntity> entities = repository.findAll();

        if (entities.isEmpty()) {
            System.out.println("No records found to edit.");
            return;
        }

        System.out.println("Select item index to edit:");
        listAllItemsWithIndexes();

        try {
            int index = Integer.parseInt(
                    input.nextLine().trim()
            );

            if (index < 0 || index >= entities.size()) {
                System.out.println("Invalid selection.");
                return;
            }

            ProductEntity entity = entities.get(index);
            ProductEntity updatedEntity = null;

            if (entity instanceof BookEntity bookEntity) {
                Book dto = Book.fromEntity(bookEntity);
                dto.edit(input);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof DiscMagEntity discMagEntity) {
                DiscMag dto = DiscMag.fromEntity(discMagEntity);
                dto.edit(input);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof MagazineEntity magazineEntity) {
                Magazine dto = Magazine.fromEntity(magazineEntity);
                dto.edit(input);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof TicketEntity ticketEntity) {
                Ticket dto = Ticket.fromEntity(ticketEntity);
                dto.edit(input);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof BatteryEntity batteryEntity) {
                Battery dto = Battery.fromEntity(batteryEntity);
                dto.edit(input);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof TireEntity tireEntity) {
                Tire dto = Tire.fromEntity(tireEntity);
                dto.edit(input);
                updatedEntity = dto.toEntity();
            }

            if (updatedEntity != null) {
                updatedEntity.setId(entity.getId());
                updatedEntity.setProductId(entity.getProductId());

                repository.save(updatedEntity);

                System.out.println("Successfully updated.");
            }

        } catch (Exception exception) {
            System.out.println("Invalid selection.");
        }
    }

    public void deleteItem() {

        List<ProductEntity> entities = repository.findAll();

        if (entities.isEmpty()) {
            System.out.println("No records found to delete.");
            return;
        }

        System.out.println("Select item index to delete:");
        listAllItemsWithIndexes();

        try {
            int index = Integer.parseInt(
                    input.nextLine().trim()
            );

            if (index < 0 || index >= entities.size()) {
                System.out.println("Invalid selection.");
                return;
            }

            ProductEntity entity = entities.get(index);

            repository.delete(entity.getId());

            System.out.println("Successfully deleted.");

        } catch (Exception exception) {
            System.out.println("Invalid selection.");
        }
    }

    public void sellItem() {

        List<ProductEntity> entities = repository.findAll();

        if (entities.isEmpty()) {
            System.out.println("No inventory found to sell.");
            return;
        }

        System.out.println("Select item index to sell:");
        listAllItemsWithIndexes();

        try {
            int index = Integer.parseInt(
                    input.nextLine().trim()
            );

            if (index < 0 || index >= entities.size()) {
                System.out.println("Invalid selection.");
                return;
            }

            ProductEntity entity = entities.get(index);
            ProductEntity updatedEntity = null;

            if (entity instanceof BookEntity bookEntity) {
                Book dto = Book.fromEntity(bookEntity);
                cashTill.sellItem(dto);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof DiscMagEntity discMagEntity) {
                DiscMag dto = DiscMag.fromEntity(discMagEntity);
                cashTill.sellItem(dto);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof MagazineEntity magazineEntity) {
                Magazine dto = Magazine.fromEntity(magazineEntity);
                cashTill.sellItem(dto);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof TicketEntity ticketEntity) {
                Ticket dto = Ticket.fromEntity(ticketEntity);
                cashTill.sellItem(dto);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof BatteryEntity batteryEntity) {
                Battery dto = Battery.fromEntity(batteryEntity);
                cashTill.sellItem(dto);
                updatedEntity = dto.toEntity();

            } else if (entity instanceof TireEntity tireEntity) {
                Tire dto = Tire.fromEntity(tireEntity);
                cashTill.sellItem(dto);
                updatedEntity = dto.toEntity();
            }

            if (updatedEntity != null) {
                updatedEntity.setId(entity.getId());
                updatedEntity.setProductId(entity.getProductId());

                repository.save(updatedEntity);

                System.out.println("Sale synchronized.");
            }

        } catch (Exception exception) {
            System.out.println("Invalid selection.");
        }
    }

    private void processFulfillment() {

        List<ProductEntity> entities = repository.findAll();

        if (entities.isEmpty()) {
            System.out.println("No inventory found.");
            return;
        }

        System.out.println(
                "Select a publication index for fulfillment:"
        );

        listAllItemsWithIndexes();

        int index = readInteger("Enter index: ");

        if (index < 0 || index >= entities.size()) {
            throw new IllegalArgumentException(
                    "Invalid product index"
            );
        }

        int quantity = readInteger(
                "Enter fulfillment quantity: "
        );

        ProductEntity selectedEntity = entities.get(index);

        String receipt = storefrontService.processFulfillment(
                selectedEntity.getId(),
                quantity
        );

        System.out.println(receipt);
    }

    private void calculateBulkDiscount() {

        List<ProductEntity> entities = repository.findAll();

        if (entities.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        System.out.println(
                "Select a product index for bulk pricing:"
        );

        listAllItemsWithIndexes();

        int index = readInteger("Enter index: ");

        if (index < 0 || index >= entities.size()) {
            throw new IllegalArgumentException(
                    "Invalid product index"
            );
        }

        int quantity = readInteger(
                "Enter order quantity: "
        );

        ProductEntity selectedEntity = entities.get(index);

        double finalTotal =
                storefrontService.calculateBulkDiscount(
                        selectedEntity.getId(),
                        quantity
                );

        System.out.printf(
                "Final transaction total: $%.2f%n",
                finalTotal
        );
    }

    private void checkBatteryCompatibility() {

        List<ProductEntity> batteries = repository.findAll()
                .stream()
                .filter(BatteryEntity.class::isInstance)
                .toList();

        if (batteries.isEmpty()) {
            System.out.println("No batteries found.");
            return;
        }

        System.out.println("Available batteries:");

        for (int index = 0; index < batteries.size(); index++) {
            ProductEntity battery = batteries.get(index);

            System.out.print(index + ". ");

            printEntityAsDto(battery);
        }

        int index = readInteger(
                "Select battery index: "
        );

        if (index < 0 || index >= batteries.size()) {
            throw new IllegalArgumentException(
                    "Invalid battery index"
            );
        }

        int requiredCca = readInteger(
                "Enter vehicle required CCA: "
        );

        ProductEntity selectedBattery = batteries.get(index);

        boolean compatible =
                automotiveService.isBatteryCompatible(
                        selectedBattery.getId(),
                        requiredCca
                );

        if (compatible) {
            System.out.println(
                    "Battery is compatible with the vehicle."
            );
        } else {
            System.out.println(
                    "Battery is not compatible because its CCA "
                            + "is below the vehicle requirement."
            );
        }
    }

    private void calculateTireEnvironmentalFee() {

        List<ProductEntity> tires = repository.findAll()
                .stream()
                .filter(TireEntity.class::isInstance)
                .toList();

        if (tires.isEmpty()) {
            System.out.println("No tires found.");
            return;
        }

        System.out.println("Available tires:");

        for (int index = 0; index < tires.size(); index++) {
            ProductEntity tire = tires.get(index);

            System.out.print(index + ". ");

            printEntityAsDto(tire);
        }

        int index = readInteger(
                "Select tire index: "
        );

        if (index < 0 || index >= tires.size()) {
            throw new IllegalArgumentException(
                    "Invalid tire index"
            );
        }

        ProductEntity selectedTire = tires.get(index);

        double fee =
                automotiveService.calculateTireEnvironmentalFee(
                        selectedTire.getId()
                );

        System.out.printf(
                "Tire environmental fee: $%.2f%n",
                fee
        );
    }

    private int readInteger(String message) {

        while (true) {
            System.out.print(message);

            String value = input.nextLine().trim();

            try {
                return Integer.parseInt(value);

            } catch (NumberFormatException exception) {
                System.out.println(
                        "Please enter a valid whole number."
                );
            }
        }
    }

    public void populate() {

        long count = repository.count();

        if (count > 0) {
            System.out.println("Database already seeded.");
            return;
        }

        System.out.println("Seeding data.");

        Faker faker = new Faker();

        for (int i = 0; i < 2; i++) {

            BookEntity book = new BookEntity(
                    faker.book().title(),
                    faker.number().randomDouble(2, 10, 50),
                    faker.number().numberBetween(1, 20),
                    faker.book().author()
            );

            repository.save(book);

            MagazineEntity magazine = new MagazineEntity(
                    faker.book().title() + " Monthly",
                    faker.number().randomDouble(2, 5, 15),
                    faker.number().numberBetween(5, 50),
                    faker.number().numberBetween(100, 500),
                    faker.date().past(30, TimeUnit.DAYS)
            );

            repository.save(magazine);

            DiscMagEntity discMag = new DiscMagEntity(
                    "Tech Disc: " + faker.app().name(),
                    faker.number().randomDouble(2, 10, 25),
                    faker.number().numberBetween(5, 30),
                    faker.number().numberBetween(50, 200),
                    faker.date().past(60, TimeUnit.DAYS),
                    faker.bool().bool()
            );

            repository.save(discMag);

            TicketEntity ticket = new TicketEntity();

            ticket.setDescription(
                    "Concert: " + faker.rockBand().name()
            );

            ticket.setPrice(
                    faker.number().randomDouble(2, 50, 150)
            );

            repository.save(ticket);

            TireEntity tire = new TireEntity(
                    faker.company().name() + " Tires",
                    faker.number().randomDouble(2, 80, 350),
                    faker.number().numberBetween(15, 22)
            );

            repository.save(tire);

            BatteryEntity battery = new BatteryEntity(
                    faker.company().name() + " Batteries",
                    faker.number().randomDouble(2, 100, 250),
                    faker.number().numberBetween(500, 950)
            );

            repository.save(battery);
        }

        System.out.println("Seeding complete.");
    }

    public SaleableItem findItem(SaleableItem item) {

        if (item instanceof Product product) {

            String uuid = product.getProductId();

            ProductEntity entity =
                    repository.findByProductId(uuid);

            if (entity instanceof BookEntity bookEntity) {
                return Book.fromEntity(bookEntity);

            } else if (entity instanceof DiscMagEntity discMagEntity) {
                return DiscMag.fromEntity(discMagEntity);

            } else if (entity instanceof MagazineEntity magazineEntity) {
                return Magazine.fromEntity(magazineEntity);

            } else if (entity instanceof TicketEntity ticketEntity) {
                return Ticket.fromEntity(ticketEntity);

            } else if (entity instanceof BatteryEntity batteryEntity) {
                return Battery.fromEntity(batteryEntity);

            } else if (entity instanceof TireEntity tireEntity) {
                return Tire.fromEntity(tireEntity);
            }
        }

        return null;
    }

    public boolean findItemExists(SaleableItem item) {
        return findItem(item) != null;
    }

    public SaleableItem getItem(SaleableItem item) {
        return findItem(item);
    }
}