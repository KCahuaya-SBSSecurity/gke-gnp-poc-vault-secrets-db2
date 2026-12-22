# Aplicación -  Módulo

## Índice

- [Contexto](#contexto-del-proyecto)
    - [Responsabilidades del componente](#responsabilidades-del-componente)
    - [Entidades](#entidades)
- [Estructura](#estructura-del-proyecto)
    - [Estructura de paquetes](#estructura-de-paquetes)
    - [Estructura de capas](#estructura-de-capas)
    - [Estructura de pruebas](#estructura-de-pruebas)
- [Funcionalidad](#funcionalidad)
    - [Entradas](#entradas)
    - [Salidas](#salidas)
- [Configuración](#configuración)
    - [Requerimientos de desarrollo](#requerimientos-de-desarrollo)
    - [Librerías](#librerías)
    - [Variables de entorno](#variables-de-entorno)
    - [Construcción del proyecto](#construcción-del-proyecto)
    - [Despliegue del componente](#despliegue-del-componente)
- [Feign Client](#integración-feign-client)
    - [Implementación](#implementación)
    - [Configuración](#configuración-1)
- [SonarQube](#análisis-de-calidad-con-sonarqube)
    - [Instalación del Plugin en el IDE](#instalación-del-plugin-en-el-ide)
    - [Autenticación con el servidor SonarQube](#autenticación-con-el-servidor-sonarqube)
    - [Ejecución local del análisis con Gradle](#ejecución-local-del-análisis-con-gradle)
- [Despliegue](#configuracion-archivos-de-despliegue)
    - [Configuracion archivos de despliegue](#convención-de-ubicación-de-artefactos-de-despliegue)

## Contexto del proyecto

### Responsabilidades del componente

Este componente contiene la funcionalidad relacionada al dominio de negocio de **Módulo** para la aplicación *
*Aplicación**. Este dominio esta relacionado con la funcionalidad de ...

This is an example!!!

### Entidades

| Entidad | Descripción                                          |
|---------|------------------------------------------------------|
| Entidad | Entidad de ejemplo dentro del dominio del componente |

## Estructura del proyecto

### Estructura de paquetes

```files
mx/com/gnp
└── aplicacion	
	├── Application.java	# Main
	├── application.yml	# Archivo de propiedades del proyecto
	├── config				# Configuración general del proyecto
	└── modulo				# Dominio de Módulo
		├── application		# Adaptadores de entradas
		|	├── config		# Configuración de adaptadores 
		|	├── mapper		# Convertidores DTOs / Entities
		|	└── model			# DTOs
		├── domain			# Objectos de negocio
		|	├── core			# DTOs
		|	├── incoming		# Puertos de entrada (Procesos funcionales)
		|	|	├── error		# Errores de lógica de negocio (Excepciones)
		|	|	└── model		# DTOs de los puertos de entrada
		|	└── outgoing		# Puertos de salida
		|		├── error		# Errores de salidas (Excepciones)
		|		└── model		# DTOs de los puertos de salida
		└── infrastructure	# Adaptadores de salidas
			├── config		# Configuración de adaptadores 
			└── model			# DTOs
```

### Estructura de capas

Por cada dominio de negocio, se considera la siguiente estructura de capas funcionales:

- **Application Layer (paquete: *application*)**: Capa de aplicación donde se encuentras las entradas al programa,
  ejemplo: REST, SOAP, Pub/Sub, Triggers de Firebase, etc. Esta capa solo debe comunicarse con la capa de dominio, solo
  atravez de los puertos de entrada (paquetes:  *domain.incoming* y *domain*).
- **Domain Layer (paquete: *domain*)**: Capa donde se resuelve la problematica del programa, es decir, donde se
  encuentra la lógica de negocio involucrada en resolver los Casos de Uso ó Historias de Usuario. Esta capa debe estar
  aislada y no debe conocer el contenido de ninguna otra capa.
- **Infrastructure Layer (paquete: *infrastructure*)**: Capa donde se conecta la tecnología involucrada en persistir la
  información o consumir algun servicio informatico. Esta capa solo puede concer la capa de dominio a través de los
  puertos de salida (paquetes: *domain.outgoing* y *domain*).

### Estructura de pruebas

```files
mx/com/gnp
└── aplicacion	
	├── application-test.yml	# Archivo de propiedades para pruebas
	├── config			# Configuración general de pruebas
	└── modulo			# Pruebas del Dominio de Módulo (BDD)
		└── domain			
			└── core		# Pruebas de componentes de software (TDD)
```

## Funcionalidad

### Entradas

#### REST

| Método  | Path             | Descripción                 |
|---------|------------------|-----------------------------|
| GET 	   | /entidades			    | Obtiene todas las entidades |
| GET 	   | /entidades/{id}	 | Obtiene una entidad         |
| POST	   | /entidades			    | Agrega una entidad          |
| PUT	    | /entidades/{id}	 | Modifica una entidad        |
| DELETE	 | /entidades/{id}	 | Borra una entidad           |

#### Pub/Sub

| Subscription                       | Descripción                   |
|------------------------------------|-------------------------------|
| entidad-agregada.aplicacion-modulo | Evento de entidad es agregada 

#### Metadata

| Path            | Descripción                              |
|-----------------|------------------------------------------|
| /management	    | Actuator endpoints                       
| /api-docs.html	 | Swagger UI - Documentación de REST       
| /api-docs		     | Documentación Open API v3 (formato JSON) 
| /api-docs.yaml	 | Documentación Open API v3 (formato YAML) 

### Salidas

#### Base de Datos

| Tablas      | Descripción |
|-------------|-------------|
| APP_ENTIDAD | Entidad     

#### Pub/Sub

| Topic             | Descripción                 |
|-------------------|-----------------------------|
| entidad-eliminada | Evento de entidad eliminada |

#### REST

##### Nofiticador

| Método | Path    | Descripción    |
|--------|---------|----------------|
| POST	  | /email	 | Envía un email |

> **Basepath**: https://api-{env}.gnp.com.mx/notificador

##### Cotizador Autos

| Método | Path     | Descripción            |
|--------|----------|------------------------|
| POST	  | /cotizar | Realiza una cotización |

> **Basepath**: https://api-{env}.gnp.com.mx/autos/cotizador

## Configuración

### Requerimientos de desarrollo

- Eclipse
    - Plugin [Lombok](https://projectlombok.org/setup/eclipse)
    - Plugin STS (Spring Tool Suite)
    - Plugin Gradle
- Java 21
- Gradle 8.7.x (O usar Wrapper)

### Librerías

- Librerías de Spring
    - Spring Boot
    - Spring Data JPA
    - Spring Actuator
    - Spring Docs
- Librerías GNP
    - Manejo de errores ([documentación](http://git.gnp.mx/arquitectura/libs/gnp-starters/gnp-starter-errors))
    - Manejo de JWT Cuentas ([documentación](http://git.gnp.mx/arquitectura/libs/gnp-starters/gnp-starter-jwt-cuentas))

> Las librerías están incluidas en el archivo *build.gradle*

### Variables de entorno

| Varibale          | Descripción                                            |
|-------------------|--------------------------------------------------------|
| ACTUATOR_ENABLED	 | Habilita los endpoints de actuator (default: *false*)  |
| API_DOC_ENABLED	  | Habilita la documentación de swagger (default: *true*) |
| LOG_LEVEL			      | Nivel de logging para el proyecto (default: *INFO*)    |

### Construcción del proyecto

#### Archivos de construcción

- **build.gradle**: Archivo de configuración de gradle. Se encuentra configuración general y el uso de las dependencias
  que utiliza el proyecto.
- **checkstyle.xml**: Archivo de configuración de reglas de *checkstyle* basada en la actual configuración
  de [Sonar](http://sonarcloud.gnp.com.mx:9000/).
- **gradle.properties**: Archivo de propiedades para Gradle. Aquí se encuentra la propiedad que peude cambiar la versión
  al proyecto si se desea modificar la forma default de asignación de versión en la construcción.
- **publish.gradle**: Archivo con la configuración de construcción del JAR y su publicación
  en [Nexus](http://nexus.gnp.mx/)
- **quality.gradle**: Archivo de configuración de análisis de calidad del código. Incluye configuración para el
  Checkstyle, Jacoco y Sonar.
- **settings.gradle**: Archivo donde se configuran los detalles del proyecto como nombre y grupo (Artifact Group &
  Artifact ID)
- **.gitlab-ci.yml**: Archivo para la construcción automática del componente.

#### Problemas en la construcción

Si al subir el nuevo proyecto, el pipeline falla con el error: *Permission Denied*, ejecutar comando:

```console
git update-index --chmod=+x gradlew 
```

A continuación hacer commit del cambio.

### Despliegue del componente

#### Despliegue Local

Para ejecutarlo desde consola:

```console
$ gradle bootRun
```

Para ejecutarlo con el JAR:

```console
$ gradle build
$ java -jar [nombre jar]
```

Para ejecutarlo en eclipse:

> Clic derecho en la clase **mx.com.gnp.aplicacion.Application.java** y darle clic en la opción **Run As > Java
Application**.

#### Despliegue QA

Utilizar [Harness](https://app.harness.io) para el despliegue automatizado del componente.

#### Despliegue UAT

Solicitar en [Service Now](https://gnpproduction.service-now.com/) el despliegue en ambiente UAT.

#### Despliegue PROD

Solicitar en [Service Now](https://gnpproduction.service-now.com/) el despliegue en ambiente PROD.

## Integración Feign Client

Se ha agregado una clase personalizada (FeignClientToken) para gestionar la autenticación en los servicios externos
consumidos mediante Feign Client. Esta clase extrae el token JWT de la petición entrante y lo reutiliza al realizar
llamadas a servicios externos que requieren autenticación.

#### Implementación

La implementación se realiza a través de un RequestInterceptor, que intercepta las solicitudes salientes de Feign y
agrega el token JWT en la cabecera Authorization.

``` java
@Slf4j
public class FeignClientToken implements RequestInterceptor {

    @Override
    public void apply(final RequestTemplate template) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String jwtToken = (String) authentication.getCredentials();

        if (StringUtils.hasText(jwtToken)) {

            String authorizationHeader = jwtToken.startsWith("Bearer ") ? jwtToken : "Bearer " + jwtToken;

            template.header("Authorization", authorizationHeader);
            template.header("accept", "application/json");
            template.header("Content-Type", "application/json");

            log.info("Se agregó el encabezado de autorización al request de Feign: {}", authorizationHeader);
        } else {
            log.info("No se encontró una autenticación válida para el request de Feign.");

        }
    }
}
```

#### Configuración

Para que Feign Client utilice este interceptor, es necesario agregar la siguiente anotación en la configuración de
Feign:

``` java
@Configuration
public class FeignConfig {
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new FeignClientToken();
    }
}
```

## Análisis de calidad con SonarQube

### Instalación del Plugin en el IDE

1. Abre tu IDE (por ejemplo, IntelliJ IDEA o Eclipse).
2. Dirígete al menú de **plugins/extensiones** y busca "SonarQube for IDE".
3. Selecciona el plugin haz clic en **Instalar**.
4. Reinicia el IDE cuando finalice la instalación.

### Autenticación con el servidor SonarQube

1. Abre las preferencias del plugin en el IDE (Settings > Tools > SonarQube).
2. Haz clic en **Add** para configurar un nuevo servidor.
3. Ingresa la URL de SonarQube: `http://sonarcloud.gnp.com.mx:9000/`
4. En el campo de autenticación, ingresa el **token de SonarQube**, el cual se encuentra definido en el archivo *
   *gradle.properties.**

### Ejecución local del análisis con Gradle

Si prefieres ejecutar el análisis sin usar el plugin, puedes hacerlo por consola :

```bash
./gradlew clean build sonar
```

## Configuración archivos de despliegue

### Convención de ubicación de artefactos de despliegue

Para garantizar una integración y automatización uniformes en todos los proyectos, **todo archivo relacionado con la
creación de contenedores o el despliegue** debe residir en la raíz del repositorio:

| Tipo de archivo                                           | Nombre obligatorio | Ubicación obligatoria |
|-----------------------------------------------------------|--------------------|-----------------------|
| Imagen Docker                                             | `Dockerfile`       | `/Dockerfile`         |
| Manifiesto de Kubernetes (Deployment + Service + Ingress) | `deployment.yml`   | `/deployment.yml`     |
| Otros manifests o scripts de GKE/GAE                      | `app.yaml`         | `/app.yaml`           |

> **Regla adicional**: cuando sea factible, consolida **Service**, **Ingress**, **ConfigMap** y demás recursos
> relacionados **dentro del mismo `deployment.yml`** como documentos múltiples separados por `---`.  
> Esto asegura que todo el stack de Kubernetes se aplique de forma atómica y facilite el rastreo de cambios
> en un único archivo durante las revisiones de código.

> **Motivo**: esta convención simplifica la detección automática por parte de pipelines, reduce errores de ruta y
> concentra la infraestructura en un solo punto, lo que agiliza la revisión en pull/merge requests.
