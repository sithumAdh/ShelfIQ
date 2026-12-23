CREATE DATABASE  IF NOT EXISTS `shelfiq` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `shelfiq`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: shelfiq
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `CategoryID` int NOT NULL AUTO_INCREMENT,
  `CategoryName` varchar(100) NOT NULL,
  `Description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`CategoryID`),
  UNIQUE KEY `CategoryName` (`CategoryName`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,'Dairy','Milk, cheese and other dairy products'),(2,'Bakery','Bread, buns and bakery products'),(3,'Beverages','Soft drinks, juices and other beverages'),(4,'Fruits and Vegetables','Fresh fruits and vegetables'),(5,'Frozen Food','Frozen meat, vegetables and ready-to-cook food');
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `discountrule`
--

DROP TABLE IF EXISTS `discountrule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `discountrule` (
  `RuleID` int NOT NULL AUTO_INCREMENT,
  `CategoryID` int NOT NULL,
  `DaysBeforeExpiry` int NOT NULL,
  `DiscountPercentage` decimal(5,2) NOT NULL,
  PRIMARY KEY (`RuleID`),
  KEY `CategoryID` (`CategoryID`),
  CONSTRAINT `discountrule_ibfk_1` FOREIGN KEY (`CategoryID`) REFERENCES `category` (`CategoryID`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `discountrule`
--

LOCK TABLES `discountrule` WRITE;
/*!40000 ALTER TABLE `discountrule` DISABLE KEYS */;
INSERT INTO `discountrule` VALUES (1,1,30,10.00),(2,1,7,25.00),(3,2,7,20.00),(4,3,7,15.00),(5,4,7,30.00),(6,5,7,20.00);
/*!40000 ALTER TABLE `discountrule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventorybatch`
--

DROP TABLE IF EXISTS `inventorybatch`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventorybatch` (
  `BatchID` int NOT NULL AUTO_INCREMENT,
  `ProductID` int NOT NULL,
  `RecordedBy` int NOT NULL,
  `QuantityReceived` int NOT NULL,
  `CurrentQuantity` int NOT NULL,
  `ReceivedDate` date NOT NULL,
  `ExpiryDate` date NOT NULL,
  `BatchStatus` varchar(30) NOT NULL,
  PRIMARY KEY (`BatchID`),
  KEY `ProductID` (`ProductID`),
  KEY `RecordedBy` (`RecordedBy`),
  CONSTRAINT `inventorybatch_ibfk_1` FOREIGN KEY (`ProductID`) REFERENCES `product` (`ProductID`),
  CONSTRAINT `inventorybatch_ibfk_2` FOREIGN KEY (`RecordedBy`) REFERENCES `user` (`userID`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventorybatch`
--

LOCK TABLES `inventorybatch` WRITE;
/*!40000 ALTER TABLE `inventorybatch` DISABLE KEYS */;
INSERT INTO `inventorybatch` VALUES (1,1,2,100,75,'2026-12-13','2026-12-26','Expiring Soon'),(2,1,3,120,109,'2026-12-18','2027-01-17','Available'),(3,2,2,150,100,'2026-12-15','2026-12-28','Expiring Soon'),(4,3,3,100,80,'2026-12-11','2027-02-06','Available'),(5,4,2,80,60,'2026-12-16','2026-12-30','Expiring Soon'),(6,5,3,70,50,'2026-12-08','2027-02-21','Available'),(7,6,2,90,78,'2026-12-19','2027-01-07','Available'),(8,7,3,60,50,'2026-12-17','2026-12-25','Expiring Soon'),(9,8,2,100,85,'2026-12-20','2027-01-22','Available'),(10,1,3,80,75,'2026-12-21','2027-03-23','Available'),(11,3,2,100,100,'2026-12-23','2027-01-15','Available'),(12,6,2,50,50,'2026-12-23','2027-01-15','Available');
/*!40000 ALTER TABLE `inventorybatch` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product`
--

DROP TABLE IF EXISTS `product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product` (
  `ProductID` int NOT NULL AUTO_INCREMENT,
  `SKU` varchar(50) NOT NULL,
  `ProductName` varchar(100) NOT NULL,
  `OriginalPrice` decimal(10,2) NOT NULL,
  `AverageDailySales` decimal(10,2) DEFAULT NULL,
  `StandardDeviationSales` decimal(10,2) DEFAULT NULL,
  `ServiceLevelFactor` decimal(5,2) DEFAULT NULL,
  `LeadTimeDays` int DEFAULT NULL,
  `SafetyStock` decimal(10,2) DEFAULT NULL,
  `ReorderPoint` decimal(10,2) DEFAULT NULL,
  `CategoryID` int NOT NULL,
  PRIMARY KEY (`ProductID`),
  UNIQUE KEY `SKU` (`SKU`),
  KEY `CategoryID` (`CategoryID`),
  CONSTRAINT `product_ibfk_1` FOREIGN KEY (`CategoryID`) REFERENCES `category` (`CategoryID`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product`
--

LOCK TABLES `product` WRITE;
/*!40000 ALTER TABLE `product` DISABLE KEYS */;
INSERT INTO `product` VALUES (1,'MILK001','Fresh Milk 1L',450.00,25.00,5.00,1.65,3,14.29,89.29,1),(2,'BREAD001','White Bread 450g',180.00,30.00,6.00,1.65,2,14.00,74.00,2),(3,'COKE500','Coca Cola 500ml',220.00,20.00,4.00,1.65,4,13.20,93.20,3),(4,'APPLE001','Red Apple 1kg',850.00,12.00,3.00,1.65,5,11.07,71.07,4),(5,'FROZEN001','Frozen Chicken 1kg',1250.00,10.00,2.50,1.65,7,10.91,80.91,5),(6,'YOGURT001','Strawberry Yogurt 500g',320.00,15.00,3.50,1.65,3,10.00,55.00,1),(7,'JUICE001','Orange Juice 1L',390.00,18.00,4.00,1.65,4,13.20,85.20,3),(8,'CARROT001','Fresh Carrots 1kg',280.00,14.00,3.00,1.65,2,7.00,35.00,4);
/*!40000 ALTER TABLE `product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchaseorder`
--

DROP TABLE IF EXISTS `purchaseorder`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchaseorder` (
  `PurchaseOrderID` int NOT NULL AUTO_INCREMENT,
  `ApprovedBy` int NOT NULL,
  `SupplierID` int NOT NULL,
  `OrderDate` date NOT NULL,
  `ExpectedDeliveryDate` date DEFAULT NULL,
  `Status` varchar(30) NOT NULL,
  `TotalAmount` decimal(10,2) NOT NULL,
  PRIMARY KEY (`PurchaseOrderID`),
  KEY `ApprovedBy` (`ApprovedBy`),
  KEY `SupplierID` (`SupplierID`),
  CONSTRAINT `purchaseorder_ibfk_1` FOREIGN KEY (`ApprovedBy`) REFERENCES `user` (`userID`),
  CONSTRAINT `purchaseorder_ibfk_2` FOREIGN KEY (`SupplierID`) REFERENCES `user` (`userID`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchaseorder`
--

LOCK TABLES `purchaseorder` WRITE;
/*!40000 ALTER TABLE `purchaseorder` DISABLE KEYS */;
INSERT INTO `purchaseorder` VALUES (1,1,4,'2026-12-20','2026-12-25','Approved',54000.00),(2,1,5,'2026-12-22','2026-12-28','Pending',84500.00),(3,1,4,'2026-12-23','2026-12-30','Received',44000.00),(5,1,4,'2026-12-23','2026-12-31','Pending',1250.00);
/*!40000 ALTER TABLE `purchaseorder` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchaseorderitem`
--

DROP TABLE IF EXISTS `purchaseorderitem`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchaseorderitem` (
  `POItemID` int NOT NULL AUTO_INCREMENT,
  `PurchaseOrderID` int NOT NULL,
  `ProductID` int NOT NULL,
  `QuantityOrdered` int NOT NULL,
  `UnitPrice` decimal(10,2) NOT NULL,
  PRIMARY KEY (`POItemID`),
  KEY `PurchaseOrderID` (`PurchaseOrderID`),
  KEY `ProductID` (`ProductID`),
  CONSTRAINT `purchaseorderitem_ibfk_1` FOREIGN KEY (`PurchaseOrderID`) REFERENCES `purchaseorder` (`PurchaseOrderID`),
  CONSTRAINT `purchaseorderitem_ibfk_2` FOREIGN KEY (`ProductID`) REFERENCES `product` (`ProductID`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchaseorderitem`
--

LOCK TABLES `purchaseorderitem` WRITE;
/*!40000 ALTER TABLE `purchaseorderitem` DISABLE KEYS */;
INSERT INTO `purchaseorderitem` VALUES (1,1,1,100,450.00),(2,1,2,50,180.00),(3,2,5,50,1250.00),(4,2,3,100,220.00),(5,3,3,100,220.00),(6,3,6,50,440.00),(7,5,2,50,25.00);
/*!40000 ALTER TABLE `purchaseorderitem` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `salestransaction`
--

DROP TABLE IF EXISTS `salestransaction`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `salestransaction` (
  `SaleID` int NOT NULL AUTO_INCREMENT,
  `BatchID` int NOT NULL,
  `RecordedBy` int NOT NULL,
  `SaleDate` date NOT NULL,
  `QuantitySold` int NOT NULL,
  `SellingPrice` decimal(10,2) NOT NULL,
  PRIMARY KEY (`SaleID`),
  KEY `BatchID` (`BatchID`),
  KEY `RecordedBy` (`RecordedBy`),
  CONSTRAINT `salestransaction_ibfk_1` FOREIGN KEY (`BatchID`) REFERENCES `inventorybatch` (`BatchID`),
  CONSTRAINT `salestransaction_ibfk_2` FOREIGN KEY (`RecordedBy`) REFERENCES `user` (`userID`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `salestransaction`
--

LOCK TABLES `salestransaction` WRITE;
/*!40000 ALTER TABLE `salestransaction` DISABLE KEYS */;
INSERT INTO `salestransaction` VALUES (1,1,2,'2026-12-14',10,450.00),(2,1,2,'2026-12-16',8,450.00),(3,1,3,'2026-12-19',7,450.00),(4,2,3,'2026-12-19',5,450.00),(5,2,3,'2026-12-21',6,450.00),(6,3,2,'2026-12-16',15,180.00),(7,3,2,'2026-12-18',18,180.00),(8,3,3,'2026-12-21',17,180.00),(9,4,3,'2026-12-15',10,220.00),(10,4,3,'2026-12-19',10,220.00),(11,5,2,'2026-12-18',8,850.00),(12,5,2,'2026-12-21',12,850.00),(13,6,3,'2026-12-13',10,1250.00),(14,6,3,'2026-12-18',10,1250.00),(15,7,2,'2026-12-20',7,320.00),(16,7,3,'2026-12-22',5,320.00),(17,8,3,'2026-12-19',5,390.00),(18,8,2,'2026-12-21',5,390.00),(19,9,2,'2026-12-21',8,280.00),(20,9,3,'2026-12-22',7,280.00),(21,10,3,'2026-12-22',5,450.00);
/*!40000 ALTER TABLE `salestransaction` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `userID` int NOT NULL AUTO_INCREMENT,
  `fullName` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phoneNumber` varchar(20) DEFAULT NULL,
  `role` varchar(30) NOT NULL,
  PRIMARY KEY (`userID`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'Kasun Perera','kasun@shelfiq.com','$2a$12$z9F36tBODTgjzyyFe/2Y8eEzQrRlSJSFpHJNUc0IH92NJMI3koeP2','0771234567','Store Manager'),(2,'Nimal Fernando','nimal@shelfiq.com','$2a$12$pSd7O3uz/BMVAFslPm3VHepcAbOj96IS1h7UfNRg7V9xmWU0ZxOpe','0712345678','Inventory Staff'),(3,'Amal Silva','amal@shelfiq.com','staff456','0753456789','Inventory Staff'),(4,'FreshMart Suppliers','freshmart@supplier.com','$2a$12$qsSiODhsAlvGmEa.EgwcSe4lq/N5G0aF3V5PsFj7gA4.Nt2woVS4S','0764567890','Supplier'),(5,'Lanka Food Distributors','lankafood@supplier.com','supplier456','0785678901','Supplier');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-23 22:46:03
