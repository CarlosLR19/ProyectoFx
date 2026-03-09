/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectomusicfx;

import lib.SqlLib;

/**
 *
 * @author carvi
 */
public class TestConexionSimple {
    public static void main(String[] args) {
        try {
            // 1️⃣ Datos de tu base de datos
            String url = "jdbc:mysql://localhost:3306/CDS?useSSL=false&serverTimezone=UTC";
            String user = "root";      // tu usuario de MySQL
            String password = "cesar1734";        // tu contraseña (vacía si no hay)

            // 2️⃣ Inicializar SqlLib con tus datos
            SqlLib sql = SqlLib.getInstance(url, user, password);

            // 3️⃣ Verificar que la conexión esté activa
            if (sql.isConnected()) {
                System.out.println("✅ Conexión exitosa a la base de datos CDS");
            } else {
                System.out.println("❌ Error al conectar con la base de datos");
            }

            // 4️⃣ Cerrar la conexión al terminar
            sql.close();

        } catch (Exception e) {
            System.out.println("❌ Excepción al conectar:");
            e.printStackTrace();
        }
    }
}
