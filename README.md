# POO_FinalProject_Bartolo
POO final project: Event Ticketing System por: Samuel Bartolo Ospina 58159.

Descripción:
el proyecto trata sobre un código que permite administrar un negocio de organización de eventos, dando la opción a los administradores de añadir, editar o eliminar zonas y eventos que se les sean solicitados, dando diversos datos como su ID, dirección del evento, disponibilidad, precio de entrada, etc.

Como funciona:

tras ser ejecutado, el programa da a escojer entre 7 diferentes opciones que permiten controlar el sistema de eventos.

1-Manage Venues(manejo de lugares):permite administrar los lugares que están disponibles para ser usados para eventos. pueden administrarse, añadirse, editarse, o eliminarse si es deseado.

2-Manage events(manejo de eventos): permite administrar los futuros eventos y escojer en que lugar se pueden hacer. pueden administrarse, añadirse, editarse, o eliminarse si es deseado.

3-Register Ticket Sale(registrar la venta de tickets): permite vender la cantidad de ticket que estén disponibles para el evento que sea escojido.

4-Search & Filter Events / Sales(buscar y filtrar eventos o ventas):es una forma rapida de buscar un evento o venta de tickets de forma mas rápida por medio de filtros de busqueda.

5-Reports & Decision Support(soporte de reportes y decisiones): lo que hace es mostrar un registro de las acciones o modificaciones que hallan ocurrido en los eventos y ver su estado de venta y cuanto han recaudado o falta por recaudar.

6-Export Data to CSV(exportar datos a CSV):exporta la información y datos de los lugares y eventos que hallan sido registrados al formato CSV, tipo hoja de calculo.

0-Save & Exit(guardar y salir):cierra el menu de opciones y guarda de forma segura los datos que hallan sido registrados en esa sesión de ejecucion.

ejemplo:

1-tras ejecutar el codigo, seleccionamos la opcion #1 (Manage Venues).

2-saldra un nuevo menu de opciones; 1. List Venues, 2. Register Venue, 3. Edit Venue, 4. Delete Venue.

3-escojemos la #2 (Register Venue)

4-colocamos su código o id, su nombre, su direccion, y la capacidad del lugar.

5-volvemos a escoger la opción #1 (Manage Venues) y nuevamente la opcion #1 (List Venues), y apareceran todos los logares registrados, estando en el final el ultimo lugar registrado.

6-escojemos en el menu principal la opción #2 (Manage Events)

7-aparecera nuevamente un submenu de opciones, escojemos la #2 (Register Concert Event) para registrar un concierto o la #3 (Register Conference Event) para una conferencia, y llenaremos los datos que se nos solicita en el tipo de evento que escojamos.

8-escojeremos la opción #2 (Manage Events) nuevamente y la #1 (List All Events) para revisar que halla sido registrado nuestro evento en el lugar que corresponde.

9-escojemos la opción #3 (Register Ticket Sale) y colocamos el código o Id del evento del que querramos vender tickets, y vendemos los tickets que deseamos sin sobrepasar el limite de cupos de nuestro evento.

10-escojemos la opcion #0 para guardar y salir.

eso seria el funcionamiento básico del programa, pero se pueden hacer más cosas como editar los eventos o lugares, el sistema de busqueda por filtros, los reportes, etc.

Diagrama de clases

```mermaid
classDiagram
    direction LR

    class Event {
        <<abstract>>
        #String eventCode
        #String name
        #LocalDate date
        #int totalCapacity
        #int ticketsSold
        #double ticketPrice
        #Venue venue
        +Event(String, String, LocalDate, int, double, Venue)
        +getEventCode() String
        +getName() String
        +getDate() LocalDate
        +getTotalCapacity() int
        +getTicketsSold() int
        +getAvailableTickets() int
        +checkAvailability(int requested) boolean
        +sellTickets(int quantity) void
        +getEventTypeDetails()* String
    }

    class ConcertEvent {
        -String mainArtist
        -String genre
        +ConcertEvent(String, String, LocalDate, int, double, Venue, String, String)
        +getMainArtist() String
        +getGenre() String
        +getEventTypeDetails() String
    }

    class ConferenceEvent {
        -String keynoteSpeaker
        -boolean includesWorkshop
        +ConferenceEvent(String, String, LocalDate, int, double, Venue, String, boolean)
        +getKeynoteSpeaker() String
        +isIncludesWorkshop() boolean
        +getEventTypeDetails() String
    }

    class Venue {
        -String code
        -String name
        -String address
        -int totalCapacity
        +Venue(String, String, String, int)
        +getCode() String
        +getName() String
        +getAddress() String
        +getTotalCapacity() int
        +validateCapacity(int requested) boolean
    }

    class TicketSale {
        -String saleId
        -LocalDateTime saleDate
        -int quantity
        -double totalAmount
        -Event event
        -Staff processedBy
        -SaleReceipt receipt
        +TicketSale(String, Event, Staff, int)
        +getSaleId() String
        +getSaleDate() LocalDateTime
        +getQuantity() int
        +getTotalAmount() double
        +calculateTotal(double unitPrice) double
        +processSale() void
    }

    class SaleReceipt {
        -String receiptId
        -double unitPrice
        -int quantity
        +SaleReceipt(String, double, int)
        +getReceiptId() String
        +getUnitPrice() String
        +getQuantity() int
        +calculateSubtotal() double
    }

    class Staff {
        -String staffId
        -String name
        -String role
        -String password
        +Staff(String, String, String, String)
        +getStaffId() String
        +getName() String
        +getRole() String
        +authenticate(String password) boolean
    }

    class Report {
        -String reportId
        -LocalDate generationDate
        -String reportType
        +Report(String, LocalDate, String)
        +getReportId() String
        +generateSummary(ArrayList~Event~, ArrayList~TicketSale~) String
    }

    class AnalyticsEngine {
        +AnalyticsEngine()
        +identifyEventsCloseToSoldOut(ArrayList~Event~ events, double thresholdPercentage) ArrayList~Event~
    }

    Event <|-- ConcertEvent : extends
    Event <|-- ConferenceEvent : extends
    Event --> Venue : hosted in
    TicketSale --> Event : corresponds to
    TicketSale --> Staff : processed by
    TicketSale *-- SaleReceipt : contains
    AnalyticsEngine ..> Event : analyzes
    Report ..> Event : summarizes
