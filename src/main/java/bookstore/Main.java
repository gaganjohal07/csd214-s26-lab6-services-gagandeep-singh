package bookstore;

import bookstore.entities.ProductEntity;
import bookstore.repositories.H2Repository;
import bookstore.repositories.IRepository;
import bookstore.repositories.InMemoryListRepository;
import bookstore.repositories.InMemoryMapRepository;
import bookstore.repositories.MySqlRepository;
import bookstore.services.AutomotiveService;
import bookstore.services.StorefrontTransactionService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner bootInput = new Scanner(System.in);

        System.out.println("=== Lab 6: Services & Dependency Injection ===");
        System.out.println("1. Volatile RAM (ArrayList - Sequential)");
        System.out.println("2. Volatile RAM (HashMap - Indexed)");
        System.out.println("3. Integration Testing (H2 In-Memory SQL)");
        System.out.println("4. Production (MySQL Database - Port 3333)");
        System.out.print("Select active storage engine: ");

        int choice = bootInput.nextInt();

        IRepository<ProductEntity> selectedRepo;

        switch (choice) {
            case 1:
                selectedRepo = new InMemoryListRepository();
                break;

            case 2:
                selectedRepo = new InMemoryMapRepository();
                break;

            case 3:
                selectedRepo = new H2Repository();
                break;

            case 4:
                selectedRepo = new MySqlRepository();
                break;

            default:
                System.out.println(
                        "Invalid selection. Using InMemoryListRepository."
                );
                selectedRepo = new InMemoryListRepository();
                break;
        }

        StorefrontTransactionService storefrontService =
                new StorefrontTransactionService(selectedRepo);

        AutomotiveService automotiveService =
                new AutomotiveService(selectedRepo);

        System.out.println();
        System.out.println(
                "Active engine: " + selectedRepo.getDataSourceType()
        );
        System.out.println();

        App app = new App(
                selectedRepo,
                storefrontService,
                automotiveService
        );

        try {
            app.run();
        } finally {
            app.shutdown();
        }
    }
}