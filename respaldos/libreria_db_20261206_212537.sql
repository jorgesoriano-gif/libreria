-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: libreria_db
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `categoria`
--

DROP TABLE IF EXISTS `categoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria` (
  `categoria_id` bigint NOT NULL AUTO_INCREMENT,
  `codigo` varchar(10) NOT NULL,
  `descripcion` varchar(150) DEFAULT NULL,
  `nombre` varchar(50) NOT NULL,
  PRIMARY KEY (`categoria_id`),
  UNIQUE KEY `UKgqotsute2hs9urwkx0rxtrbb3` (`codigo`),
  UNIQUE KEY `UK35t4wyxqrevf09uwx9e9p6o75` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categoria`
--

LOCK TABLES `categoria` WRITE;
/*!40000 ALTER TABLE `categoria` DISABLE KEYS */;
INSERT INTO `categoria` VALUES (1,'CAT-001',NULL,'Novela'),(2,'CAT-002',NULL,'Texto escolar'),(3,'CAT-003',NULL,'Infantil'),(4,'CAT-004',NULL,'Útiles de escritorio'),(5,'CAT-005',NULL,'Papelería');
/*!40000 ALTER TABLE `categoria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cliente`
--

DROP TABLE IF EXISTS `cliente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente` (
  `cliente_id` bigint NOT NULL AUTO_INCREMENT,
  `correo` varchar(120) DEFAULT NULL,
  `documento` varchar(15) DEFAULT NULL,
  `nombre` varchar(80) NOT NULL,
  `telefono` varchar(15) DEFAULT NULL,
  PRIMARY KEY (`cliente_id`),
  UNIQUE KEY `UKg18g15ijpoftfxm5v87awpbym` (`documento`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente`
--

LOCK TABLES `cliente` WRITE;
/*!40000 ALTER TABLE `cliente` DISABLE KEYS */;
INSERT INTO `cliente` VALUES (1,NULL,'45871236','María Quispe','987654321'),(2,NULL,'20512345678','Colegio San Martín S.A.C.','014567890');
/*!40000 ALTER TABLE `cliente` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_orden_compra`
--

DROP TABLE IF EXISTS `detalle_orden_compra`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_orden_compra` (
  `detalle_orden_id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int NOT NULL,
  `cantidad_recibida` int NOT NULL,
  `costo_unitario` decimal(12,2) NOT NULL,
  `orden_id` bigint NOT NULL,
  `producto_id` bigint NOT NULL,
  PRIMARY KEY (`detalle_orden_id`),
  KEY `FKiaciyi2uvj8pgaykkmqi07m5h` (`orden_id`),
  KEY `FK7oeckpu1s80v9h85i6l0abmmb` (`producto_id`),
  CONSTRAINT `FK7oeckpu1s80v9h85i6l0abmmb` FOREIGN KEY (`producto_id`) REFERENCES `producto` (`producto_id`),
  CONSTRAINT `FKiaciyi2uvj8pgaykkmqi07m5h` FOREIGN KEY (`orden_id`) REFERENCES `orden_compra` (`orden_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_orden_compra`
--

LOCK TABLES `detalle_orden_compra` WRITE;
/*!40000 ALTER TABLE `detalle_orden_compra` DISABLE KEYS */;
INSERT INTO `detalle_orden_compra` VALUES (1,5,0,80.00,1,3),(2,50,0,70.00,1,5);
/*!40000 ALTER TABLE `detalle_orden_compra` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_venta`
--

DROP TABLE IF EXISTS `detalle_venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_venta` (
  `detalle_id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `producto_id` bigint NOT NULL,
  `venta_id` bigint NOT NULL,
  PRIMARY KEY (`detalle_id`),
  KEY `FKmi06vmeg5th7wdow1mxcqg78e` (`producto_id`),
  KEY `FKhj0bf0515yg7equ11ab4xgq3f` (`venta_id`),
  CONSTRAINT `FKhj0bf0515yg7equ11ab4xgq3f` FOREIGN KEY (`venta_id`) REFERENCES `venta` (`venta_id`),
  CONSTRAINT `FKmi06vmeg5th7wdow1mxcqg78e` FOREIGN KEY (`producto_id`) REFERENCES `producto` (`producto_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_venta`
--

LOCK TABLES `detalle_venta` WRITE;
/*!40000 ALTER TABLE `detalle_venta` DISABLE KEYS */;
INSERT INTO `detalle_venta` VALUES (1,1,6.50,6,1),(2,1,39.50,2,2);
/*!40000 ALTER TABLE `detalle_venta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movimiento_inventario`
--

DROP TABLE IF EXISTS `movimiento_inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `movimiento_inventario` (
  `movimiento_id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int NOT NULL,
  `fecha` datetime(6) NOT NULL,
  `motivo` varchar(100) DEFAULT NULL,
  `tipo` enum('ENTRADA','SALIDA') NOT NULL,
  `orden_id` bigint DEFAULT NULL,
  `producto_id` bigint NOT NULL,
  `usuario_id` bigint NOT NULL,
  `venta_id` bigint DEFAULT NULL,
  PRIMARY KEY (`movimiento_id`),
  KEY `FKja40cw46le0e0p46mjuare6se` (`orden_id`),
  KEY `FKd6bavqmj4o0mvn82ve46jac9v` (`producto_id`),
  KEY `FKt6p6ejpbblav1phv0lgjpeg4r` (`usuario_id`),
  KEY `FKqyxf5wtarxb932vjlyuxxrg24` (`venta_id`),
  CONSTRAINT `FKd6bavqmj4o0mvn82ve46jac9v` FOREIGN KEY (`producto_id`) REFERENCES `producto` (`producto_id`),
  CONSTRAINT `FKja40cw46le0e0p46mjuare6se` FOREIGN KEY (`orden_id`) REFERENCES `orden_compra` (`orden_id`),
  CONSTRAINT `FKqyxf5wtarxb932vjlyuxxrg24` FOREIGN KEY (`venta_id`) REFERENCES `venta` (`venta_id`),
  CONSTRAINT `FKt6p6ejpbblav1phv0lgjpeg4r` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`usuario_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `movimiento_inventario`
--

LOCK TABLES `movimiento_inventario` WRITE;
/*!40000 ALTER TABLE `movimiento_inventario` DISABLE KEYS */;
INSERT INTO `movimiento_inventario` VALUES (1,1,'2026-12-06 19:19:20.631214','Venta INT-000001','SALIDA',NULL,6,1,1),(2,1,'2026-12-06 19:29:46.551962','Venta INT-000002','SALIDA',NULL,2,1,2);
/*!40000 ALTER TABLE `movimiento_inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orden_compra`
--

DROP TABLE IF EXISTS `orden_compra`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orden_compra` (
  `orden_id` bigint NOT NULL AUTO_INCREMENT,
  `estado` enum('PENDIENTE','RECIBIDA') NOT NULL,
  `fecha_emision` datetime(6) NOT NULL,
  `fecha_entrega_estimada` date DEFAULT NULL,
  `fecha_recepcion` datetime(6) DEFAULT NULL,
  `numero` varchar(30) NOT NULL,
  `total` decimal(12,2) NOT NULL,
  `proveedor_id` bigint NOT NULL,
  `usuario_id` bigint NOT NULL,
  PRIMARY KEY (`orden_id`),
  UNIQUE KEY `UKln74irvvbcksfgwkiyoyknw1h` (`numero`),
  KEY `FK4hot15yseux1nb8r801w3cdmd` (`proveedor_id`),
  KEY `FKfsubg3klqr36b1l27h6g5vvsv` (`usuario_id`),
  CONSTRAINT `FK4hot15yseux1nb8r801w3cdmd` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedor` (`proveedor_id`),
  CONSTRAINT `FKfsubg3klqr36b1l27h6g5vvsv` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`usuario_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orden_compra`
--

LOCK TABLES `orden_compra` WRITE;
/*!40000 ALTER TABLE `orden_compra` DISABLE KEYS */;
INSERT INTO `orden_compra` VALUES (1,'PENDIENTE','2026-12-06 20:13:26.240939','2026-12-08',NULL,'OC-000001',3900.00,2,1);
/*!40000 ALTER TABLE `orden_compra` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `producto`
--

DROP TABLE IF EXISTS `producto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `producto` (
  `producto_id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `autor` varchar(80) DEFAULT NULL,
  `codigo` varchar(20) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `stock` int NOT NULL,
  `stock_minimo` int NOT NULL,
  `titulo` varchar(120) NOT NULL,
  `categoria_id` bigint NOT NULL,
  PRIMARY KEY (`producto_id`),
  UNIQUE KEY `UKkxdt4u9c4w6vveo7ylph4pd09` (`codigo`),
  KEY `FKodqr7965ok9rwquj1utiamt0m` (`categoria_id`),
  CONSTRAINT `FKodqr7965ok9rwquj1utiamt0m` FOREIGN KEY (`categoria_id`) REFERENCES `categoria` (`categoria_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `producto`
--

LOCK TABLES `producto` WRITE;
/*!40000 ALTER TABLE `producto` DISABLE KEYS */;
INSERT INTO `producto` VALUES (1,_binary '','Mario Vargas Llosa','LIB-0001',69.90,12,3,'Conversación en La Catedral',1),(2,_binary '','José María Arguedas','LIB-0002',39.50,7,3,'Los ríos profundos',1),(3,_binary '','Antoine de Saint-Exupéry','LIB-0003',29.90,20,5,'El principito',3),(4,_binary '','Varios','LIB-0004',45.00,15,5,'Matemática 5.º primaria',2),(5,_binary '','Clorinda Matto de Turner','LIB-0005',34.00,1,3,'Aves sin nido',1),(6,_binary '',NULL,'PAP-0001',6.50,59,20,'Cuaderno cuadriculado A4',4),(7,_binary '',NULL,'PAP-0002',1.50,200,50,'Lapicero azul',4),(8,_binary '',NULL,'PAP-0003',22.00,25,10,'Papel bond A4 (500 hojas)',5);
/*!40000 ALTER TABLE `producto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proveedor`
--

DROP TABLE IF EXISTS `proveedor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proveedor` (
  `proveedor_id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `correo` varchar(120) DEFAULT NULL,
  `direccion` varchar(200) DEFAULT NULL,
  `razon_social` varchar(150) NOT NULL,
  `ruc` varchar(11) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`proveedor_id`),
  UNIQUE KEY `UKawwnjxxy3vxst1ynt3tlqqbhu` (`ruc`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proveedor`
--

LOCK TABLES `proveedor` WRITE;
/*!40000 ALTER TABLE `proveedor` DISABLE KEYS */;
INSERT INTO `proveedor` VALUES (1,_binary '','ventas@andina.example.com',NULL,'Distribuidora de Libros Andina S.A.C.','20123456789','012345678'),(2,_binary '','pedidos@papelera.example.com',NULL,'Papelera Central E.I.R.L.','20987654321','017654321');
/*!40000 ALTER TABLE `proveedor` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rol`
--

DROP TABLE IF EXISTS `rol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rol` (
  `rol_id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(30) NOT NULL,
  PRIMARY KEY (`rol_id`),
  UNIQUE KEY `UK43kr6s7bts1wqfv43f7jd87kp` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rol`
--

LOCK TABLES `rol` WRITE;
/*!40000 ALTER TABLE `rol` DISABLE KEYS */;
INSERT INTO `rol` VALUES (1,'Administrador'),(3,'Encargado de inventario'),(2,'Vendedor');
/*!40000 ALTER TABLE `rol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `usuario_id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `nombre` varchar(80) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `usuario` varchar(30) NOT NULL,
  `rol_id` bigint NOT NULL,
  PRIMARY KEY (`usuario_id`),
  UNIQUE KEY `UKi02kr8ui5pqddyd7pkm3v4jbt` (`usuario`),
  KEY `FKshkwj12wg6vkm6iuwhvcfpct8` (`rol_id`),
  CONSTRAINT `FKshkwj12wg6vkm6iuwhvcfpct8` FOREIGN KEY (`rol_id`) REFERENCES `rol` (`rol_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,_binary '','Administrador General','$2a$10$REY3LMz2EppBOB0tUKukZ.8HWODmQn/eBLQhQXyd40PosSMX90E3S','admin',1),(2,_binary '','Vendedor Uno','$2a$10$E/naDIoZqUL7YnHgJOgH1.KdEByy9TYxMfWd1B316diKCUpXAW4S.','vendedor1',2),(3,_binary '\0','Vendedor Dos (inactivo)','$2a$10$hK0JDlg/vkHCgEgNLGMuQuJy.dkvhcpljemuF.Yrmd1dZ.aD.gTQi','vendedor2',2),(4,_binary '','Encargado Inventario','$2a$10$xHZXebihT27QBkdKNGui/.3E1mJNaCyxUCH4huAv2iTh4Lh8pQf9O','inventario1',3);
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `venta`
--

DROP TABLE IF EXISTS `venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `venta` (
  `venta_id` bigint NOT NULL AUTO_INCREMENT,
  `fecha` datetime(6) NOT NULL,
  `metodo_pago` varchar(20) NOT NULL,
  `monto_pagado` decimal(10,2) DEFAULT NULL,
  `nro_comprobante` varchar(12) NOT NULL,
  `tipo_comprobante` varchar(20) NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `cliente_id` bigint DEFAULT NULL,
  `usuario_id` bigint NOT NULL,
  PRIMARY KEY (`venta_id`),
  UNIQUE KEY `UK9l5ke6fth86tr7gu216gmuhig` (`nro_comprobante`),
  KEY `FKa7yaj59nfh3gft0h38o5bv472` (`cliente_id`),
  KEY `FKb28d98ltkhb0f8g3qypy8q2tl` (`usuario_id`),
  CONSTRAINT `FKa7yaj59nfh3gft0h38o5bv472` FOREIGN KEY (`cliente_id`) REFERENCES `cliente` (`cliente_id`),
  CONSTRAINT `FKb28d98ltkhb0f8g3qypy8q2tl` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`usuario_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `venta`
--

LOCK TABLES `venta` WRITE;
/*!40000 ALTER TABLE `venta` DISABLE KEYS */;
INSERT INTO `venta` VALUES (1,'2026-12-06 19:19:20.507832','EFECTIVO',NULL,'INT-000001','NOTA_VENTA',6.50,NULL,1),(2,'2026-12-06 19:29:46.376599','EFECTIVO',NULL,'INT-000002','NOTA_VENTA',39.50,NULL,1);
/*!40000 ALTER TABLE `venta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'libreria_db'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-06 21:25:37
