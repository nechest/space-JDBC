package com.space.jdbc;

import com.space.jdbc.config.ConnectionManager;
import com.space.jdbc.model.Report;
import com.space.jdbc.service.BusinessQueryService;
import com.space.jdbc.service.CrudService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private final CrudService crudService = new CrudService();
    private final BusinessQueryService queryService = new BusinessQueryService();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Main application = new Main();
        try {
            if (args.length > 0 && "--demo".equals(args[0])) {
                application.runDemo();
            } else {
                application.runMenu();
            }
        } catch (Exception e) {
            System.err.println("Ошибка приложения: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConnectionManager.close();
        }
    }

    private void runMenu() {
        boolean running = true;
        while (running) {
            System.out.println("""

                    ╔══════════════════════════════════════╗
                    ║    SPACE TRAVEL — JDBC CONSOLE      ║
                    ╠══════════════════════════════════════╣
                    ║ 1. Показать клиентов                ║
                    ║ 2. Показать рейсы                   ║
                    ║ 3. Показать билеты                  ║
                    ║ 4. CRUD клиентов                    ║
                    ║ 5. Купить билет                     ║
                    ║ 6. Бизнес-запросы                   ║
                    ║ 7. Запустить демонстрацию           ║
                    ║ 0. Выход                            ║
                    ╚══════════════════════════════════════╝
                    """);
            System.out.print("Выбор: ");
            try {
                switch (scanner.nextLine().trim()) {
                    case "1" -> crudService.printClients();
                    case "2" -> crudService.printFlights();
                    case "3" -> crudService.printTickets();
                    case "4" -> runCrudMenu();
                    case "5" -> purchaseTicket();
                    case "6" -> printReports();
                    case "7" -> runDemo();
                    case "0" -> running = false;
                    default -> System.out.println("Неизвестная команда.");
                }
            } catch (Exception e) {
                System.out.println("Операция не выполнена: " + e.getMessage());
            }
        }
    }

    private void runCrudMenu() throws SQLException {
        System.out.println("1. CREATE  2. UPDATE  3. DELETE  4. Полная демонстрация");
        switch (scanner.nextLine().trim()) {
            case "1" -> {
                System.out.print("ФИО: ");
                String fio = scanner.nextLine();
                System.out.print("Багаж: ");
                System.out.println(crudService.createClient(
                        fio, new BigDecimal(scanner.nextLine())));
            }
            case "2" -> {
                System.out.print("ID: ");
                int id = Integer.parseInt(scanner.nextLine());
                System.out.print("ФИО: ");
                String fio = scanner.nextLine();
                System.out.print("Багаж: ");
                System.out.println(crudService.updateClient(
                        id, fio, new BigDecimal(scanner.nextLine())));
            }
            case "3" -> {
                System.out.print("ID: ");
                System.out.println("Удалено: "
                        + crudService.deleteClient(Integer.parseInt(scanner.nextLine())));
            }
            case "4" -> crudService.runCrudDemo();
            default -> System.out.println("Неизвестная команда.");
        }
    }

    private void purchaseTicket() throws SQLException {
        System.out.print("ID клиента: ");
        int clientId = Integer.parseInt(scanner.nextLine());
        System.out.print("ID рейса: ");
        int flightId = Integer.parseInt(scanner.nextLine());
        System.out.print("ID капсулы: ");
        int capsuleId = Integer.parseInt(scanner.nextLine());
        System.out.print("Цена: ");
        int id = crudService.purchaseTicket(
                clientId, flightId, capsuleId, new BigDecimal(scanner.nextLine()));
        System.out.println("Билет создан, id=" + id);
    }

    private void printReports() throws SQLException {
        for (Report report : queryService.loadAllReports()) {
            System.out.println("\n=== " + report.title() + " ===");
            report.lines().forEach(System.out::println);
        }
    }

    private void runDemo() throws SQLException {
        crudService.printClients();
        crudService.printFlights();
        crudService.printTickets();
        System.out.println("\n=== CRUD-демонстрация ===");
        crudService.runCrudDemo();
        printReports();
    }
}
