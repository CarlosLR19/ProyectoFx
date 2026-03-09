module com.mycompany.proyectomusicfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;

    
    opens com.mycompany.proyectomusicfx to javafx.fxml;
    opens com.mycompany.proyectomusicfx.controllers to javafx.fxml;
    
    exports com.mycompany.proyectomusicfx;
    requires jbcrypt;
    requires javafx.base;
    requires javafx.graphics;
    requires java.base;

    opens com.mycompany.proyectomusicfx.objects to javafx.base;


}
