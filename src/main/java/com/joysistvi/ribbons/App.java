package com.joysistvi.ribbons;

import com.joysistvi.ribbons.config.DbConnection;
import com.joysistvi.ribbons.model.User;
import com.joysistvi.ribbons.model.enums.Role;
import com.joysistvi.ribbons.repository.CategoryRepository;
import com.joysistvi.ribbons.repository.CategoryRepositoryImpl;
import com.joysistvi.ribbons.repository.CustomerRepository;
import com.joysistvi.ribbons.repository.CustomerRepositoryImpl;
import com.joysistvi.ribbons.repository.EventCategoryRepository;
import com.joysistvi.ribbons.repository.EventCategoryRepositoryImpl;
import com.joysistvi.ribbons.repository.EventRepository;
import com.joysistvi.ribbons.repository.EventRepositoryImpl;
import com.joysistvi.ribbons.repository.ItemRepository;
import com.joysistvi.ribbons.repository.ItemRepositoryImpl;
import com.joysistvi.ribbons.repository.PaymentRepository;
import com.joysistvi.ribbons.repository.PaymentRepositoryImpl;
import com.joysistvi.ribbons.repository.RentalRepository;
import com.joysistvi.ribbons.repository.RentalRepositoryImpl;
import com.joysistvi.ribbons.repository.ReportRepository;
import com.joysistvi.ribbons.repository.ReportRepositoryImpl;
import com.joysistvi.ribbons.repository.SizeRepository;
import com.joysistvi.ribbons.repository.SizeRepositoryImpl;
import com.joysistvi.ribbons.repository.UserRepository;
import com.joysistvi.ribbons.repository.UserRepositoryImpl;
import com.joysistvi.ribbons.service.CategoryService;
import com.joysistvi.ribbons.service.CategoryServiceImpl;
import com.joysistvi.ribbons.service.CustomerService;
import com.joysistvi.ribbons.service.CustomerServiceImpl;
import com.joysistvi.ribbons.service.EventCategoryService;
import com.joysistvi.ribbons.service.EventCategoryServiceImpl;
import com.joysistvi.ribbons.service.EventService;
import com.joysistvi.ribbons.service.EventServiceImpl;
import com.joysistvi.ribbons.service.ItemService;
import com.joysistvi.ribbons.service.ItemServiceImpl;
import com.joysistvi.ribbons.service.PaymentService;
import com.joysistvi.ribbons.service.PaymentServiceImpl;
import com.joysistvi.ribbons.service.RecommendationService;
import com.joysistvi.ribbons.service.RecommendationServiceImpl;
import com.joysistvi.ribbons.service.RentalService;
import com.joysistvi.ribbons.service.RentalServiceImpl;
import com.joysistvi.ribbons.service.ReportService;
import com.joysistvi.ribbons.service.ReportServiceImpl;
import com.joysistvi.ribbons.service.SizeService;
import com.joysistvi.ribbons.service.SizeServiceImpl;
import com.joysistvi.ribbons.service.UserService;
import com.joysistvi.ribbons.service.UserServiceImpl;
import com.joysistvi.ribbons.view.CategoryView;
import com.joysistvi.ribbons.view.ConsoleInput;
import com.joysistvi.ribbons.view.CustomerView;
import com.joysistvi.ribbons.view.EventCategoryView;
import com.joysistvi.ribbons.view.EventView;
import com.joysistvi.ribbons.view.ItemView;
import com.joysistvi.ribbons.view.LoginView;
import com.joysistvi.ribbons.view.PaymentView;
import com.joysistvi.ribbons.view.ReceiptView;
import com.joysistvi.ribbons.view.RecommendationView;
import com.joysistvi.ribbons.view.RentalView;
import com.joysistvi.ribbons.view.ReportView;
import com.joysistvi.ribbons.view.ReturnView;
import com.joysistvi.ribbons.view.SizeView;
import com.joysistvi.ribbons.view.UserView;

public class App {

    private final LoginView loginView;
    private final UserView userView;
    private final CustomerView customerView;
    private final CategoryView categoryView;
    private final SizeView sizeView;
    private final EventView eventView;
    private final EventCategoryView eventCategoryView;
    private final ItemView itemView;
    private final RentalView rentalView;
    private final PaymentView paymentView;
    private final ReturnView returnView;
    private final RecommendationView recommendationView;
    private final ReceiptView receiptView;
    private final ReportView reportView;

    public App() {
        DbConnection dbConnection = new DbConnection();

        UserRepository userRepository = new UserRepositoryImpl(dbConnection);
        UserService userService = new UserServiceImpl(userRepository);
        this.loginView = new LoginView(userService);
        this.userView = new UserView(userService);

        CustomerRepository customerRepository = new CustomerRepositoryImpl(dbConnection);
        CustomerService customerService = new CustomerServiceImpl(customerRepository);
        this.customerView = new CustomerView(customerService);

        CategoryRepository categoryRepository = new CategoryRepositoryImpl(dbConnection);
        CategoryService categoryService = new CategoryServiceImpl(categoryRepository);
        this.categoryView = new CategoryView(categoryService);

        SizeRepository sizeRepository = new SizeRepositoryImpl(dbConnection);
        SizeService sizeService = new SizeServiceImpl(sizeRepository);
        this.sizeView = new SizeView(sizeService);

        EventRepository eventRepository = new EventRepositoryImpl(dbConnection);
        EventService eventService = new EventServiceImpl(eventRepository);
        this.eventView = new EventView(eventService);

        EventCategoryRepository eventCategoryRepository = new EventCategoryRepositoryImpl(dbConnection);
        EventCategoryService eventCategoryService = new EventCategoryServiceImpl(eventCategoryRepository,
                eventRepository, categoryRepository);
        this.eventCategoryView = new EventCategoryView(eventCategoryService, eventService, categoryService);

        ItemRepository itemRepository = new ItemRepositoryImpl(dbConnection);
        ItemService itemService = new ItemServiceImpl(itemRepository, categoryRepository, sizeRepository);
        this.itemView = new ItemView(itemService, categoryService, sizeService);

        PaymentRepository paymentRepository = new PaymentRepositoryImpl(dbConnection);

        RentalRepository rentalRepository = new RentalRepositoryImpl(dbConnection);
        RentalService rentalService = new RentalServiceImpl(rentalRepository, customerRepository,
                eventRepository, itemRepository, userRepository, paymentRepository);
        this.rentalView = new RentalView(rentalService, customerService, eventService);

        PaymentService paymentService = new PaymentServiceImpl(paymentRepository, rentalRepository, userRepository);
        this.paymentView = new PaymentView(paymentService, rentalService);

        this.returnView = new ReturnView(rentalService, itemService);

        RecommendationService recommendationService = new RecommendationServiceImpl(eventCategoryRepository,
                eventRepository, itemRepository);
        this.recommendationView = new RecommendationView(recommendationService, eventService);

        this.receiptView = new ReceiptView(rentalService, paymentService);

        ReportRepository reportRepository = new ReportRepositoryImpl(dbConnection);
        ReportService reportService = new ReportServiceImpl(reportRepository);
        this.reportView = new ReportView(reportService);
    }

    public static void main(String[] args) {
        App app = new App();
        app.run();
    }

    public void run() {
        while (true) {
            ConsoleInput.clearScreen();
            System.out.println("\n==============================================");
            System.out.println("   RIBBONS - Lolita Rental Bridal Boutique");
            System.out.println("==============================================");
            System.out.println("1. Login");
            System.out.println("0. Exit");

            int choice = ConsoleInput.readInt("Choice: ");
            switch (choice) {
                case 1 -> {
                    User currentUser = loginView.promptLogin();

                    if (currentUser == null) {
                        return;
                    }

                    System.out.println("\nWelcome, " + currentUser.getUsername() + " (" + currentUser.getRole() + ")!");

                    if (currentUser.getRole() == Role.ADMIN) {
                        adminDashboard(currentUser);
                    } else {
                        staffDashboard(currentUser);
                    }

                    System.out.println("\nLogged out " + currentUser.getUsername() + ".");
                }
                case 0 -> {
                    System.out.println("\nExiting RIBBONS. Goodbye!");
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    ConsoleInput.pause();
                }
            }
        }
    }

    public void adminDashboard(User currentUser) {
        while (true) {
            ConsoleInput.clearScreen();
            System.out.println("\n==============================================");
            System.out.println("   RIBBONS - Admin Dashboard");
            System.out.println("==============================================");
            System.out.println("1. Manage Users");
            System.out.println("2. Manage Customers");
            System.out.println("3. Manage Categories");
            System.out.println("4. Manage Sizes");
            System.out.println("5. Manage Events");
            System.out.println("6. Manage Items");
            System.out.println("7. Manage Rentals");
            System.out.println("8. Manage Payments");
            System.out.println("9. Manage Event Categories");
            System.out.println("10. Manage Returns");
            System.out.println("11. Item Recommendations");
            System.out.println("12. Print Receipt");
            System.out.println("13. Reports");
            System.out.println("0. Logout");

            int choice = ConsoleInput.readInt("Choice: ");
            switch (choice) {
                case 1 -> userView.handleMenu(currentUser);
                case 2 -> customerView.handleMenu();
                case 3 -> categoryView.handleMenu();
                case 4 -> sizeView.handleMenu();
                case 5 -> eventView.handleMenu();
                case 6 -> itemView.handleMenu();
                case 7 -> rentalView.handleMenu(currentUser);
                case 8 -> paymentView.handleMenu(currentUser);
                case 9 -> eventCategoryView.handleMenu();
                case 10 -> returnView.handleMenu();
                case 11 -> recommendationView.handleMenu();
                case 12 -> receiptView.handleMenu();
                case 13 -> reportView.handleMenu();
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    ConsoleInput.pause();
                }
            }
        }
    }

    public void staffDashboard(User currentUser) {
        while (true) {
            ConsoleInput.clearScreen();
            System.out.println("\n==============================================");
            System.out.println("   RIBBONS - Staff Dashboard");
            System.out.println("==============================================");
            System.out.println("1. Manage Customers");
            System.out.println("2. Manage Items");
            System.out.println("3. Manage Rentals");
            System.out.println("4. Manage Payments");
            System.out.println("5. Manage Returns");
            System.out.println("6. Item Recommendations");
            System.out.println("7. Print Receipt");
            System.out.println("0. Logout");

            int choice = ConsoleInput.readInt("Choice: ");
            switch (choice) {
                case 1 -> customerView.handleMenu();
                case 2 -> itemView.handleMenu();
                case 3 -> rentalView.handleMenu(currentUser);
                case 4 -> paymentView.handleMenu(currentUser);
                case 5 -> returnView.handleMenu();
                case 6 -> recommendationView.handleMenu();
                case 7 -> receiptView.handleMenu();
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    ConsoleInput.pause();
                }
            }
        }
    }
}