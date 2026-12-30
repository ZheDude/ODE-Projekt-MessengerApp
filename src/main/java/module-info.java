module ode.app.messenger.odemessengerapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires java.xml;


    opens ode.app.messenger.odemessengerapp to javafx.fxml;
    exports ode.app.messenger.odemessengerapp;
    opens ode.app.messenger.odemessengerapp.common to com.fasterxml.jackson.databind;
    exports ode.app.messenger.odemessengerapp.common;

    opens ode.app.messenger.odemessengerapp.ui to javafx.fxml;
    exports ode.app.messenger.odemessengerapp.ui;
}