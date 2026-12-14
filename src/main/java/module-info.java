module ode.app.messenger.odemessengerapp {
    requires javafx.controls;
    requires javafx.fxml;


    opens ode.app.messenger.odemessengerapp to javafx.fxml;
    exports ode.app.messenger.odemessengerapp;
}