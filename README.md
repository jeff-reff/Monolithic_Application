  Context: This is a monolithic application that is supposed to manage the campus library and study rooms. Since this is Monolithic, the entire system runs on one system. This means that all components share memory and communicate through Java calls instead of over a network.


  Requirements: For this application, the requirements are to create a monolithic application using 7 different design patterns. There also must be test cases, use cases, and UML diagrams.


  Design Patterns: The different design patterns that are used in this application are strategy, factory, observer, state, builder, decorator, and facade.
  
  1. Strategy: replaces the nested if/else in calculateLateFee(), and this allows the addition of new member fee rules without editing existing code
  2. Factory: appears in the Member class and centralizes member creation while bundling fee strategy, room booking rules, and each role's loan limit
  3. Observer: appears in LibraryEventManager class and replaces the if/else printing in sendNotification(); the library actions emit an event once, and then the notification channels react independently
  4. State: replaces the raw string checks and enforces transitions like borrow() and returnBook(); this appears in the BookState and BookContext classes
  5. Builder: replaces the StringBuilder concatenation in generateReport() and separates the report configuration from the rest of the logic; appears in ReportBuilder class
  6. Decorator: replaces the if statements that check for rare books and wraps the member base fee calculation to apply the rare book surcharge without changing any base strategies; appears in RareBookFeeDecorator()
  7. Facade: replaces LibraryDriver talking directly to LibraryManager, which allows the HTTP layer to have a clean API over the members, catalog, state transitions, events, and fees; appears in LibraryFacade()


Refactoring:
 - Before: Essentially all the business logic was inside the LibraryManager class. It utilized string based checks, nested if/else chains, fee calculations, notification channels, and report formatting. The LibraryDriver class also directly called the LibraryManager class, meaning that any change to fees, members, or notifications required changing the manager class.
   
 - After: The application was decomposed into single responsibility components behind the LibraryFacade. Utilizing the design patterns mentioned above to separate each distinct responsibility from the others. This is better for managing future changes or implementation to the application in the future, while also making the code easier to understand. This also allows for better testing as each pattern can be tested independently from one another, making it easier to find the source of any issues.
