-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL,ALLOW_INVALID_DATES';

-- -----------------------------------------------------
-- Schema eventos_fisi
-- -----------------------------------------------------
DROP SCHEMA IF EXISTS `eventos_fisi` ;

-- -----------------------------------------------------
-- Schema eventos_fisi
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `eventos_fisi` DEFAULT CHARACTER SET utf8 ;
USE `eventos_fisi` ;

-- -----------------------------------------------------
-- Table `eventos_fisi`.`tipo_asistente`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `eventos_fisi`.`tipo_asistente` (
  `Cod_Tipo_Asis` INT NOT NULL AUTO_INCREMENT,
  `descripcion` VARCHAR(45) NULL DEFAULT NULL,
  PRIMARY KEY (`Cod_Tipo_Asis`),
  UNIQUE INDEX `Cod_Tipo_Asis_UNIQUE` (`Cod_Tipo_Asis` ASC))
  ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8;


-- -----------------------------------------------------
-- Table `eventos_fisi`.`ambiente`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `eventos_fisi`.`ambiente` (
  `cod_ambiente` INT NOT NULL AUTO_INCREMENT,
  `ubicacion` VARCHAR(45) NULL,
  PRIMARY KEY (`cod_ambiente`),
  UNIQUE INDEX `cod_ambiente_UNIQUE` (`cod_ambiente` ASC))
  ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `eventos_fisi`.`ponente`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `eventos_fisi`.`ponente` (
  `cod_ponente` VARCHAR(8) NOT NULL,
  `DNI` VARCHAR(8) NOT NULL,
  `nombres` VARCHAR(45) NOT NULL,
  `apellido_pat` VARCHAR(45) NULL,
  `apellido_mat` VARCHAR(45) NULL,
  `CorreoElectronico` VARCHAR(45) NULL,
  `Provincia` VARCHAR(45) NULL,
  `Ciudad` VARCHAR(45) NULL,
  `Pais` VARCHAR(45) NULL,
  `Direccion` VARCHAR(45) NULL,
  `Telefono` VARCHAR(45) NULL,
  `Password` VARCHAR(8) NOT NULL,
  `FechaNacimiento` DATE NOT NULL,
  `Sexo` VARCHAR(45) NOT NULL,
  `Institucion` VARCHAR(45) NULL,
  `Cargo` VARCHAR(45) NULL,
  `filename` VARCHAR(250) NULL,
  PRIMARY KEY (`cod_ponente`),
  UNIQUE INDEX `cod_ponente_UNIQUE` (`cod_ponente` ASC),
  UNIQUE INDEX `DNI_UNIQUE` (`DNI` ASC))
  ENGINE = InnoDB
  COMMENT = '										';


-- -----------------------------------------------------
-- Table `eventos_fisi`.`conferencia_programada`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `eventos_fisi`.`conferencia_programada` (
  `Id_Conferencia_Programada` INT NOT NULL AUTO_INCREMENT,
  `hora_inicio` VARCHAR(45) NULL,
  `hora_fin` VARCHAR(45) NULL,
  `dia` VARCHAR(45) NULL,
  `codigo_ponente` VARCHAR(8) NOT NULL,
  `codigo_ambiente` INT NOT NULL,
  PRIMARY KEY (`Id_Conferencia_Programada`),
  INDEX `fk_conferencia_programada_ponente1_idx` (`codigo_ponente` ASC),
  INDEX `fk_conferencia_programada_ambiente1_idx` (`codigo_ambiente` ASC),
  CONSTRAINT `fk_conferencia_programada_ponente1`
  FOREIGN KEY (`codigo_ponente`)
  REFERENCES `eventos_fisi`.`ponente` (`cod_ponente`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_conferencia_programada_ambiente1`
  FOREIGN KEY (`codigo_ambiente`)
  REFERENCES `eventos_fisi`.`ambiente` (`cod_ambiente`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
  ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `eventos_fisi`.`asistente`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `eventos_fisi`.`asistente` (
  `id_asistente` INT NOT NULL AUTO_INCREMENT,
  `cod_asistente` VARCHAR(45) NOT NULL,
  `nombres` VARCHAR(45) NULL,
  `apellido_pat` VARCHAR(45) NULL,
  `apellido_mat` VARCHAR(45) NULL,
  `password` VARCHAR(20) NOT NULL,
  `correoelectronico` VARCHAR(45) NULL,
  `provincia` VARCHAR(45) NULL,
  `ciudad` VARCHAR(45) NULL,
  `pais` VARCHAR(45) NULL,
  `direccion` VARCHAR(45) NULL,
  `telefono` VARCHAR(45) NULL,
  `fechanacimiento` VARCHAR(45) NOT NULL,
  `sexo` VARCHAR(45) NULL,
  `institucion` VARCHAR(45) NULL,
  `dni` VARCHAR(45) NOT NULL,
  `cargo` VARCHAR(45) NULL,
  `codtipoasistente` INT NOT NULL,
  PRIMARY KEY (`id_asistente`),
  INDEX `fk_asistente_tipo_asistente_idx` (`codtipoasistente` ASC),
  UNIQUE INDEX `cod_asistente_UNIQUE` (`cod_asistente` ASC),
  UNIQUE INDEX `dni_UNIQUE` (`dni` ASC),
  CONSTRAINT `fk_asistente_tipo_asistente`
  FOREIGN KEY (`codtipoasistente`)
  REFERENCES `eventos_fisi`.`tipo_asistente` (`Cod_Tipo_Asis`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
  ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `eventos_fisi`.`cuenta_pago`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `eventos_fisi`.`cuenta_pago` (
  `id_cuenta_pago` INT NOT NULL AUTO_INCREMENT,
  `cod_cuenta` VARCHAR(45) NULL,
  `codigotipo` VARCHAR(45) NULL,
  `estado` VARCHAR(45) NULL,
  PRIMARY KEY (`id_cuenta_pago`))
  ENGINE = InnoDB;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;

-- -----------------------------------------------------
-- Data for table `eventos_fisi`.`tipo_asistente`
-- -----------------------------------------------------
START TRANSACTION;
USE `eventos_fisi`;
INSERT INTO `eventos_fisi`.`tipo_asistente` (`Cod_Tipo_Asis`, `descripcion`) VALUES (1, 'Alumno universitario');
INSERT INTO `eventos_fisi`.`tipo_asistente` (`Cod_Tipo_Asis`, `descripcion`) VALUES (2, 'Profesor universitario');
INSERT INTO `eventos_fisi`.`tipo_asistente` (`Cod_Tipo_Asis`, `descripcion`) VALUES (3, 'Ajeno a la facultad');

COMMIT;


-- -----------------------------------------------------
-- Data for table `eventos_fisi`.`ponente`
-- -----------------------------------------------------
START TRANSACTION;
USE `eventos_fisi`;
INSERT INTO `eventos_fisi`.`ponente` (`cod_ponente`, `DNI`, `nombres`, `apellido_pat`, `apellido_mat`, `CorreoElectronico`, `Provincia`, `Ciudad`, `Pais`, `Direccion`, `Telefono`, `Password`, `FechaNacimiento`, `Sexo`, `Institucion`, `Cargo`, `filename`) VALUES ('asCaaaar', '00000001', 'Ponente', 'Prueba', 'Ficticio', 'ponente@example.com', 'Lima', 'Lima', 'Peru', 'Av Ejemplo 123', '000000000', 'sample01', '1980-01-01', 'M', 'UNMSM', NULL, NULL);

COMMIT;


-- -----------------------------------------------------
-- Data for table `eventos_fisi`.`asistente`
-- -----------------------------------------------------
START TRANSACTION;
USE `eventos_fisi`;
INSERT INTO `eventos_fisi`.`asistente` (`id_asistente`, `cod_asistente`, `nombres`, `apellido_pat`, `apellido_mat`, `password`, `correoelectronico`, `provincia`, `ciudad`, `pais`, `direccion`, `telefono`, `fechanacimiento`, `sexo`, `institucion`, `dni`, `cargo`, `codtipoasistente`) VALUES (1, '1', 'Asistente', 'Ejemplo', 'Ficticio', '123456789', 'correo@gmail.com', NULL, NULL, NULL, 'Av Ejemplo 456', NULL, '1980-01-02', 'M', 'UNMSM', '00000002', 'Programador', 1);

COMMIT;

