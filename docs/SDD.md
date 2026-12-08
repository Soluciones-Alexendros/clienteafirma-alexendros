AutoFirma Alexendros · Especificación de diseño de software

Versión documental 1.0 · 8 de diciembre de 2026 · Corte de la auditoría: 7 de diciembre de 2026 · Estado: propuesta para implementación
Destinatarios: mantenimiento del cliente, integración con sedes, responsables de paquetes, QA, accesibilidad y publicación.

1. Decisión de producto y alcance

El primer entregable será un candidato comunitario reproducible que permita elegir una identidad, firmar un documento y verificar qué certificado se usó. Tendrá dos recorridos de aceptación: firma local desde escritorio y firma devuelta al portal que la solicitó. Ambos deberán completarse con el paquete instalado. El identificador de versión de ese candidato se asignará al preparar el corte. Se conservarán el tag y los activos históricos para que sus usuarios puedan identificar exactamente qué descargaron.

La unidad de entrega es una versión concreta del cliente con sus plataformas, formatos, paquetes y servicios declarados. La unidad de desarrollo es un cambio revisable con una prueba de aceptación. Esta especificación enlaza ambas unidades mediante los paquetes P01–P15, los ensayos T01–T24 y las puertas de publicación D1–D10. El anexo A asigna los 120 PR de la auditoría a un paquete, recoge su disposición y permite recuperar el original.

Línea

Compromiso de implementación

Núcleo de la primera candidata

Firma local y desde portal, identidad verificable, canal local, NSS, PDF multifirmado, formatos F2, DEB, acceso por teclado y Orca, publicación verificable.

Primer perfil Linux propuesto

Debian/Ubuntu x86-64 con DEB y Arch x86-64 con el formato que P01 y P09 seleccionen y verifiquen. Firefox y Chromium. Registrar versiones exactas de distribución, navegador, JDK y escritorio.

Capacidades condicionadas

ARM64, macOS/Llavero, Windows/almacén nativo, RPM, Flatpak, AppImage, Edge, DNIe, PKCS#11 y servicios remotos llevan ensayos propios. Una capacidad que ya se ofrezca a usuarios se trata como compromiso de compatibilidad hasta aprobar y comunicar su cambio de soporte.

Evolución posterior

Tema FlatLaf, presentación avanzada de marca visible, rendimiento XMP, modernización de módulos heredados e integración trifásica ampliada. P08, P12 y P13 definen la secuencia y cómo promover cada capacidad.

Integración institucional

Tratar como afirmaciones distintas «compila», «funciona en laboratorio» y «aceptado por una sede». Reservar la última para una prueba autorizada del servicio concreto.

Cómo leer el documento. Los apartados 2–5 fijan el punto de partida y el contrato que debe preservar el código. Los apartados 6–9 indican qué implementar, en qué orden y cómo probarlo. Los apartados 10–11 establecen la decisión de publicación, la vuelta atrás y el mantenimiento. El anexo A es la lista de decisiones upstream; el B contiene las fuentes.

2. Línea base y evidencia que hay que renovar

Referencia fijada para diseñar

Consecuencia

Fork master, 93aa30a5c695ab26216a129bfccfd62f37256350

El POM declara 1.9.2, el README atribuye 1.9.1 al POM y hay un identificador legible 1_9_1. Inventariar sus consumidores antes de renombrarlo. POM

CTT master, bd9254be70004be095b1251b5a4af15b9d392dd9, y develop, 31480380473ad17295a0bc3173f4711c92bb9e6c

Usar master para la base estable y consultar develop para correcciones con evolución propia. Antepasado común del fork y master oficial: 0d7f3cf01fb65d2be5b245622d2c8f490f36e718.

Tag comunitario v1.9.2-autofirma-alexendros, commit e01bbf7d3578a4edba278e1f7629e44667458bc2

El POM del commit declara 1.9.1. La publicación pública encontrada en la auditoría es la prerelease 1.9.1. Los activos del borrador descrito en el PR comunitario #198 requieren inspección por digest.

Auditoría anterior del fork

Pasaron make lint test-community smoke interop-selftest. El barrido de make security-material señaló el código de lectura de un PEM como posible secreto. La vía local de accesibilidad se omitió por falta de pytest. La compilación íntegra, sedes, Orca y DNIe quedan como trabajo de validación.

CI observada

Interop de push registró éxito en A1–A4. El paso de navegadores usa espejo TLS por defecto y A4 permite fallo bajo cierta configuración. El job programado de imagen DSS del mismo SHA falló en Trivy. Conservar ambos hechos y volver a obtener reportes por formato para la candidata.

Prototipo usado como entrada de diseño, pendiente de evaluación de uso

Representa flujo local con documentos sintéticos, búsqueda, dos titulares homónimos, revisión, cancelación y resultado simulado. Sirve de especificación observable para Swing. La prueba equivalente del producto deberá comparar el certificado presente en la firma generada.

Límite de la evidencia. La revisión previa es una fotografía. Al iniciar P01 se recalculan referencias, estados de PR, versiones efectivas, ejecuciones y activos. Este SDD especifica trabajo futuro. Ninguna puerta obtiene PASA por aparecer aquí o por heredar el estado «hecho» de una fase histórica.

3. Arquitectura y contratos

Se conserva el monorepo Maven, el escritorio Swing, la CLI y el contrato público de AutoScript/afirma://. Se propone extraer estado compartido donde hay dos listas desalineadas, varias conexiones que forman una operación o responsabilidades distintas de firma y entrega. La ampliación de la API de red requiere una decisión de compatibilidad separada. Los siguientes nombres de registros son modelos lógicos propuestos y pueden implementarse con tipos existentes o clases inmutables compatibles con Java 8.

Componente

Lugar inicial en el repositorio

Contrato del cambio

Adaptadores

afirma-simple (escritorio, CLI, lanzador de protocolo), configurador y portal de prueba

Traducen la entrada a una operación con origen, documentos, opciones y destino. La CLI preserva argumentos, resultados y modo no interactivo documentados. El adaptador de escritorio pide consentimiento explícito.

Almacén e identidad

afirma-core-keystores, afirma-keystores-mozilla, afirma-ui-core-jse-keystores

El proveedor resuelve la clave privada. El selector mantiene un identificador de almacén, alias y huella de certificado; la misma referencia llega a revisión y firma. El PIN se entrega al proveedor por su vía ya admitida.

Canal y sesión

ServiceInvocationManager, CommandProcessorThread, AfirmaWebSocketServerManager, AfirmaWebSocketServer, LocalChannelSessions y WebSocketSessionValidator

El listener administra el transporte; la operación posee fragmentos, protocolo, estado y resultado. Compartir el registro existente de validación donde sea aplicable. La desconexión de un socket no borra automáticamente una sesión reanudable.

Firma y validación

Módulos afirma-crypto-*, ValidatePdfSignature, servicios trifásicos

El motor produce el artefacto con la identidad confirmada. La verificación contrasta contenido y firmantes conforme al formato, política de confianza e instante de prueba. En operación real la interfaz conserva el estado «sin comprobar» hasta disponer de validación.

Presentación y entrega

SignPanel, ConfirmSignatureDialog, SignResultPanel, VisorPanel, adaptador web y escritor de archivo

Modelos separados para resultado de firma, persistencia local, devolución a sede y estado de validación. Un error de entrega conserva la distinción con un error criptográfico.

Distribución y pruebas

pom.xml, Makefile, scripts/, packaging/, vectors/, tests/, .github/workflows/

Producen candidato inmutable, evidencia de construcción y ensayos sobre los activos que recibirá el usuario.

3.1 Modelo de datos y vida útil

Registro

Campos mínimos

Invariante y persistencia

Referencia de certificado

Tipo y referencia opaca del almacén/perfil, alias original y huella SHA-256 del certificado DER

La huella comprueba identidad y el alias permite localizar la clave en ese almacén. Dos certificados homónimos pueden coexistir. Solo en memoria de la operación.

Documento preparado

Referencia local o entrada del integrador, tamaño, formato detectado y digest de contenido

La autorización corresponde a los bytes que se firman. Si el archivo cambia entre revisión y ejecución se solicita nueva revisión. Para lotes, conservar correspondencia por elemento.

Operación

ID interno efímero, canal, versión negociada si procede, origen con nivel de verificación, opciones, referencias de documentos y certificado confirmado

Separar afirmaciones de la sede de los atributos verificados localmente. Un cambio de documentos, opciones relevantes o identidad invalida el consentimiento previo.

Sesión de transporte

ID del canal admitido, modo de compatibilidad, versión, caducidad, fragmentos limitados, estado de operación y entrega

Estado en memoria con exclusión por sesión; liberación por cierre o expiración. Mantener el comportamiento de los consumidores históricos que P03 caracterice.

Resultado por documento

Referencia de entrada, fase alcanzada, código de error estable o referencia a salida, estado de validación y de entrega

Una entrada puede estar firmada y pendiente de entrega. Una operación de lote puede terminar con resultados parciales visibles.

Evidencia de release

SHA, tag, digest del activo, caso, plataforma, herramienta/versión, resultado, enlace a evidencia, responsable y fecha

Usar datos sintéticos y pruebas redactadas. Firmas generadas con identidades reales, documentos, PIN, tokens y perfiles personales quedan fuera de los artefactos de CI.

3.2 Estado y comportamiento ante interrupciones

Estado / evento

Resultado contractual

Documento listo → certificado elegido

La referencia seleccionada existe en el modelo visible. Si el filtro la oculta o el almacén cambia, se descarta la selección y se desactiva continuar.

Revisado → autorizar

Se vuelve a resolver el alias dentro del mismo almacén y se comprueba huella y contenido. Ante discrepancia se vuelve a revisar. Un PIN cancelado antes de firmar termina como cancelación.

Firmando → resultado

Una operación lógica tiene una única ejecución de firma por documento autorizado. En un resultado incierto tras invocar al proveedor se informa del estado y se evita repetir automáticamente la operación.

Firmado → guardar o devolver

Escribir en un temporal restringido del mismo destino y completar mediante operación atómica cuando se admita. Resolver colisiones con decisión explícita. Si falla el guardado, preservar el original.

Devolución pendiente → confirmada / indeterminada

Si el protocolo ofrece confirmación y reentrega segura, reutilizar la misma salida durante la sesión. Si no puede saberse si la sede recibió el resultado, informar al usuario y permitir verificar el trámite antes de repetir.

Caducidad, reinicio o lote cancelado

Invalidar recursos de sesión. Indicar cuáles llegaron a firmarse. Ningún mensaje debe presentar una cancelación posterior como reversión de documentos ya firmados o entregados.

3.3 Decisiones técnicas y alternativas

Decisión

Motivo y coste asumido

Condición de revisión

Identidad individual unida al elemento mostrado

Corregir solo el índice deja expuestos cambios de filtro o de perfil. Conservar huella implica una comprobación adicional al firmar.

Medir el tiempo en almacenes grandes y con tarjeta; optimizar caché de metadatos conservando la verificación final.

Estado por sesión lógica y enlace local explícito

El campo estático mezcla usuarios del canal. El estado exclusivo del hilo pierde fragmentos en reconexiones legítimas. Se añade gestión de ciclo de vida.

Confirmar semántica v3 y v4.1 con clientes reales de referencia y el modo de compatibilidad existente.

Evolución incremental de Swing

Permite reutilizar accesibilidad, traducciones, diálogos de proveedor y usuarios de teclado. El tema alternativo introduce una dependencia que revisar y empaquetar.

Mantener opción del sistema hasta aprobar equivalencia funcional, HiDPI, accesibilidad y rendimiento.

Corregir semántica PDF antes de cambiar proveedores

Un único salto de PDFBox, iText y proveedor cripto dificultaría atribuir una regresión. Mantener ramas de ensayo separadas cuesta ejecuciones adicionales.

Cualquier sustitución de iText/OpenPDF exige compatibilidad de formatos, licencias, inventario de transitivas y pruebas de archivos históricos.

Candidato nuevo, activos inmutables

Un tag reutilizado rompería la asociación entre código y descarga verificada. Un nuevo candidato obliga a repetir empaquetado y firma.

Si cambian el SHA o los bytes de un activo, renovar evidencias dependientes y emitir identificador inequívoco.

4. Interfaces, seguridad y privacidad

Canal de la sede. Mantener la sintaxis pública de invocación, las versiones soportadas y los códigos SAF observables. El objeto de sesión lleva la versión negociada desde el arranque hasta el despacho y los reintentos. Probar v3 y v4/4.1 conforme a la compatibilidad efectiva de la línea base. Registrar puertos y direcciones de escucha en el ensayo, tanto para socket TLS como para WebSocket. La autorización del origen, el control de sesión y el enlace a loopback se comprueban por separado. Un origen comunicado por el cliente se presenta como declarado; solo se rotula como verificado cuando existe una asociación de confianza comprobable.

Concurrencia y recursos. Agregar fragmentos únicamente a la sesión que los aceptó, limitar tamaños, volumen total y operaciones simultáneas, y liberar memoria al expirar. Derivar límites de la línea base y los lotes soportados, publicar los valores antes del piloto y ensayarlos en el límite y justo fuera de él. Reutilizar las propiedades configurables de TTL y orígenes de LocalChannelSessions. La elevación de strictWebSocketSession o strictTriphaseToken a valor predeterminado requiere matriz de compatibilidad, aviso y migración específica.

Almacenes y red. Resolver primero preferencia, invocación y perfil solicitado; después inicializar NSS. La caché se identifica por tipo, perfil efectivo y configuración aplicable. Se invalida ante cambio de perfil, retirada de tarjeta o reinicio solicitado. Si el proveedor impide cambiar de base en el mismo proceso, presentar recuperación por reinicio explícito; cualquier aislamiento por proceso se ensayará por separado. La política de destinos permitidos cubre resolución, establecimiento de conexión y redirecciones en las rutas pertinentes. Conservar TLS estricto por defecto y recuperar con un mensaje accionable ante confianza desconocida.

Diagnóstico. Registrar un identificador efímero de operación, fase, duración, módulo, versión negociada y código de resultado. Redactar rutas personales, certificados identificables, NIF, tokens y cuerpos de documentos. «Copiar diagnóstico» muestra lo que se copiará y funciona sin envío automático. Las métricas de usabilidad proceden de sesiones consentidas de ensayo.

CLI y compatibilidad. Fijar salidas, códigos de proceso y comportamiento de cancelación para las combinaciones soportadas antes de modificar UI o empaquetado. Validar argumentos con espacios, caracteres internacionales y configuración multilínea en los lanzadores de paquete. Los nuevos controles de identidad se aplican también a la selección explícita por almacén y alias. La confirmación gráfica se reserva para los recorridos interactivos definidos.

5. Experiencia de usuario y accesibilidad

Vista

Contrato verificable

Casos que debe cubrir la implementación

Inicio

Acción principal «Seleccionar documentos». Soltar archivos y usar teclado conducen al mismo modelo. «Comprobar una firma» abre el visor.

Fichero vacío, ilegible, tipo ambiguo, lote con entrada no admitida. Mostrar cómo recuperarse y qué entradas siguen disponibles.

Solicitud de una sede

Mostrar operación solicitada, origen con su nivel de confianza, número de documentos y destino de respuesta.

Origen desconocido, cancelación y retorno al navegador. Evitar confundir «firmado» con «trámite registrado».

Certificado

Búsqueda local por nombre/NIF, independiente de tildes y separadores. Mostrar titular, emisor, uso, vigencia y almacén. Identificadores personales parcialmente ocultos en la lista.

Dos homónimos, fila no representable, filtro vacío, selección perdida, cambio de almacén y tarjeta retirada. Anunciar recuento y exigir selección visible.

Revisión y PIN

Documento, identidad, formato y salida en el resumen. Acción «Firmar N documentos». PIN gestionado por el proveedor. Las preferencias técnicas quedan agrupadas en opciones avanzadas.

Volver conserva contexto, modificar un dato invalida autorización, cancelar mantiene el archivo inicial. No ocultar la identidad elegida al ampliar el texto.

Resultado

Mostrar por separado generación, validación y entrega. Acciones específicas «Abrir carpeta», «Ver detalles» o «Comprobar estado en la sede».

Disco lleno, validación indeterminada, firma parcial, retorno interrumpido y reintento de entrega permitido.

Sistema visual

Usar UIDefaults para superficies, borde, texto, foco y estados. Respetar fuentes y alto contraste del sistema. Aplicar tema a selector, revisión y resultado antes de extenderlo.

Claro, oscuro, alto contraste y 200 % de escala. El lector identifica el control y el estado. Texto o símbolo acompaña a cada color semántico.

Realizar las tareas de aceptación con español y comprobar recursos y parámetros en las seis variantes documentadas (ES, CA, EU, GL, VA y EN). Reutilizar la hoja F7 para los tres diálogos y ampliarla al resultado. En el piloto de cinco participantes se pide que los cinco identifiquen documento y titular y que al menos cuatro completen cada tarea ordinaria sin asistencia. Registrar cualquier elección de identidad errónea como bloqueo. La muestra sirve para decidir sobre el piloto y exige ensayos técnicos adicionales. Guía W3C para software no web

6. Paquetes de implementación

P0 bloquea la primera candidata en el perfil afectado. P1 completa la experiencia y las verificaciones de distribución. P2 cubre extensiones con activación propia. En una extensión que ya figure como soportada, su aceptación pasa a ser bloqueante para esa plataforma. Las responsabilidades de la tabla son roles propuestos, pendientes de asignar a personas al abrir cada tarea.

Paquete y responsable

Requisitos, entregable y trabajo que puede revisarse en un PR

Depende de

Aceptación

P01 · Corte y versión · Release · P0

Inventariar tags, activos públicos y borrador por SHA/digest. Generar ficha de candidata y matriz de soporte con plataforma, formato, navegador y JDK. Corregir distinción entre baseline, versión de desarrollo y descarga. Comprobar versión efectiva Maven, nombre legible, manifiesto, CLI, GUI y paquetes.

Inicio

T01, D1

P02 · Identidad · Keystores/UI · P0

Añadir primero la regresión de filas omitidas. Asociar fila, alias, almacén y certificado a un modelo único. Conectar selección, resumen, uso efectivo de la clave y confirmación de la huella de salida. Conservar filtrado de entradas no aptas, especialmente #561 y #570.

P01

T02, T03, D4

P03 · Canal y sesión · Protocolo · P0

Separar en cambios revisables: enlace local, propagación de versión, aislamiento de fragmentos y caducidad. Preservar el validador del fork. Probar cancelación y reentrega en el transporte real. Abrir aparte el cambio de política de destinos y los diagnósticos TLS.

P01

T04–T06, D5, D7

P04 · NSS y perfiles · Linux/keystores · P0

Portar primero los ensayos de #607. Alinear precarga con almacén solicitado, invalidar caché y detectar perfiles nativos, Snap y XDG desde una única lógica compartida por instalación y reparación. Probar el modelo de P02 con almacenes reales de laboratorio.

P01, P02 para la prueba integrada

T03, T07, T08, D4

P05 · PDF y formatos · Criptografía/QA · P0

Seleccionar la revisión firmada más reciente con el número de revisión. Probar con dos y tres firmantes. En PR separado actualizar PDFBox de ambos consumidores y medir regresiones. Conservar firmas previas, salidas F2 y semántica de validación de documentos alterados.

P01

T09, T10, D3

P06 · Dependencias y seguridad · Seguridad/build · P0

Levantar árbol de dependencias efectivo y escanear el JAR sombreado. Resolver o contener SpongyCastle transitivo y documentar alcance. Caracterizar sustitución PDF/iText antes de adoptarla. Corregir detector PEM con pares positivo/negativo, preservar constructor XML seguro y revisar temporales. Recuperar la construcción y escaneo de la imagen DSS.

P01; P05 para aprobar cambios de biblioteca PDF

T10–T12, D2, D7

P07 · Recorrido de firma · UX/cliente · P1

Incorporar búsqueda local y traducciones con atribución a #566. Implementar revisión explícita y resultado por documento. Separar operación local y solicitud de sede, conservar acción de cancelar y decidir reentrega por capacidad del protocolo.

P02; P03 para el recorrido web

T02, T13, T14, D4, D8, D9

P08 · Diseño visual y accesibilidad · UX/QA · P1

Centralizar valores visuales, preparar piloto FlatLaf opcional a partir de #568 y evaluar con el tema del sistema. Conservar navegación, foco, diálogos nativos y traducciones. Publicar acta Orca y resultados del piloto; el tema se promueve tras comparación con la interfaz previa.

P07

T13–T15, D8

P09 · Distribución Linux · Empaquetado · P1

Construir paquetes desde el mismo JAR o documentar y cotejar exactamente el JAR interno que contengan. Verificar runtime, metadatos, iconos, lanzadores, CA y handler. Ensayar instalación, actualización, coexistencia y retirada. Completar ARM64 combinando #435/#575 con rutas de #554 cuando se anuncie.

P01, P04, P06

T08, T16, T17, D2, D6

P10 · Interoperabilidad verificable · QA de integración · P0

Construir una sede sintética que invoque el cliente instalado, registre devolución y valide la firma. Mantener el espejo TLS para el ensayo rápido. Fijar validador y política de prueba, añadir PAdES y resto de formatos anunciados a la cobertura independiente. Conservar informe por archivo.

P02–P06; P09 para ensayos con paquete distribuible

T06, T09, T10, T18, D3–D5

P11 · Candidato, promoción y retirada · Release/seguridad · P0

Generar SBOM, checksums, firmas, procedencia y dossier. Confrontar dos construcciones limpias. Descargar la candidata en un entorno limpio, verificarla, instalarla y probar el flujo completo. Promover los bytes ya aceptados y ensayar retirada.

P01–P10 según matriz, P14; P12/P13 si se anuncian sus capacidades

T01, T18, T22, T23, D1–D10

P12 · Extensiones de plataforma y producto · Mantenedores nativos/PDF · P2

Tratar como entregas independientes: macOS/Llavero y cierre durante firma web, Windows/almacén y actualización, marca visible multipágina, XMP en documentos grandes y formatos/lanzadores heredados demandados. Documentar la decisión de soporte de cada variante del anexo.

P02, P03, P05; P09 para paquetes Linux derivados

T15, T17, T19, T20, D3, D4, D6, D9

P13 · Trifásica e integración institucional · Integraciones · P2

Probar los tres WAR en laboratorio: prefirmar, firmar, postfirmar, recuperar y validar resultado. Separar compatibilidad Javax/Tomcat y eventual línea Jakarta. Registrar FIRe e Integr@ por compilación, laboratorio y servicio autorizado; resolver iText por origen confiable antes de declarar Integr@ completo.

P03, P05, P06

T10, T21, D3, D5, D7

P14 · Operación, soporte y rendimiento · Soporte/QA · P1

Catalogar errores SAF accionables, diagnóstico redactado, ayuda ciudadana, límites y canales. Ensayar disco lleno, permisos, pérdida de conexión y lote parcial. Construir corpus de rendimiento y comprobar accesibilidad de la recuperación.

P01 para línea base; P03, P05, P07 para cierre

T14, T20, T23, D7, D9, D10

P15 · Relación upstream · Mantenimiento · Continua

Mantener PR-origen, licencia/autoría, commit equivalente, decisión, prueba y enlace al cambio comunitario. Sustituir la revisión monolítica de #590 por aportaciones atómicas cuando proceda. Conciliar master/develop antes de portar y revisar la respuesta de terceros.

P01; se ejecuta en cada paquete

T24, D10

Fases del programa original y entrega propuesta

Fase

Cómo se conserva el trabajo previo

F0/F1 · Manifiesto y línea base

P01 fija las tres identidades de versión y P15 conserva el origen de cada aportación.

F2 · Vectores

P05/P10 complementan el fichero generado con verificación de firmantes, contenido y validador independiente.

F3 · Cadena de suministro

P06/P11 conectan SBOM, doble construcción, análisis y firma con la descarga efectiva.

F4/F5 · Proveedores y JDK

P06 compara proveedores realmente empaquetados; P09/P10 verifican compilación en JDK 8 y ejecución en el runtime JDK 21 propuesto, además de los ya prometidos.

F6/F7 · Paquetes y accesibilidad

P07–P09 y P12 ensayan las combinaciones publicadas y el flujo real con lector.

F8/F9 · Servicios

P13 mantiene resultados distintos para cliente local, laboratorio, FIRe e Integr@ y deja constancia de dependencias externas.

F10 · Retorno al CTT

P15 propone parches con prueba y atribución verificables. El estado del PR oficial queda registrado aunque la versión comunitaria continúe su ciclo.

7. Secuencia de trabajo y control de cambios

Corte y caracterización. P01 y el inventario inicial de P15. Archivar el informe previo, generar manifiesto de referencias, ejecutar las pruebas existentes, definir las plataformas que se anuncian y asignar custodios. Hito H1: otro mantenedor puede identificar y reconstruir la línea base.

Corrección de invariantes. Abrir ramas independientes para P02, P03 y P05. P04 puede comenzar con fixtures de perfil, P06 con inventario y detector. Cada corrección funcional incluye su caso positivo y el caso de regresión aplicable. H2: coinciden identidad y contenido, no se mezclan sesiones y el resultado PDF es independiente del orden de campos.

Integración del producto. P07 y P08 sobre el selector estabilizado. P09 prepara paquetes; P10 une portal, candidato y validador. P14 comprueba recuperación. Ejecutar aquí los ensayos de hardware y los de P12/P13 exigidos por la matriz publicada. H3: acta por flujo y plataforma, incluida una firma devuelta a la sede simulada.

Candidato congelado. P11 obtiene un SHA único, construye JAR y paquetes, publica los activos en borrador y ejecuta D1–D10 contra ellos. Toda corrección posterior produce otro candidato o activo identificado y reabre las pruebas afectadas. H4: decisión firmada por responsable de publicación con referencias a las evidencias.

Promoción y seguimiento. Verificar los bytes servidos públicamente, ejecutar una instalación limpia, actualizar soporte y vigilar incidencias de la versión. P15 envía aportaciones cuando estén listas y mantiene el historial de cierres.

El camino que condiciona la publicación Linux pasa por P01 → P02/P03/P04 → P09/P10 → P11. En paralelo deben terminar P05/P06 y el trabajo de accesibilidad y recuperación aplicable. La disponibilidad de hardware, usuarios de Orca, custodios de firma y entornos de integración determina el calendario. En H1 se asignarán fechas y personas para estas pruebas; publicar una fecha antes de disponer de esos recursos no aporta evidencia de viabilidad.

Un PR de implementación identifica paquete, revisión padre, PR externo y decisión; indica módulos y consumidores afectados, cambio observable, riesgo de compatibilidad, pruebas antes/después, política de migración, reversión y enlaces a resultados. Los cambios de UI no deben arrastrar sustituciones de proveedores criptográficos. Al portar parches se conservan atribución y avisos aplicables. Revisar la procedencia de dependencias y licencias en la revisión técnica.

8. Plan de verificación y trazabilidad

Los nombres T01–T24 designan casos a implementar o completar. Se podrán automatizar con Maven/JUnit, los scripts del repositorio y Playwright, según el nivel. Un paso manual adjunta fecha, versión, entorno y observador. «Esperado» es el criterio de aceptación. Los fixtures criptográficos se generan para el ensayo; los secretos efímeros se destruyen al finalizar.

Caso

Preparación y acción

Esperado y evidencia

T01 · Versiones

Tomar tag firmado, resolver SHA, leer POM efectivo, manifiesto, versión de CLI/GUI y metadatos de cada paquete. Repetir con fixture de metadatos incongruentes.

Coincidencia según regla documentada de sufijo comunitario; la discordancia bloquea. Guardar matriz y fingerprint de la clave de publicación.

T02 · Identidad

Cargar dos homónimos más una entrada omitida antes de ellos. Cambiar orden, filtrar por nombre/NIF, borrar selección y firmar con la segunda identidad.

Cada fila devuelve su alias y almacén. Búsqueda sin coincidencias impide continuar. La huella que extrae el validador coincide con la revisada.

T03 · Cambio de contexto

Cambiar certificado, perfil o bytes del documento tras revisar. Retirar token o cancelar PIN.

El cambio invalida revisión o devuelve error recuperable. Cancelar antes del uso de la clave deja cero salidas y cero respuestas de éxito.

T04 · Escucha

Iniciar el servicio desde la aplicación instalada y observar las direcciones enlazadas de ambos transportes.

Solo direcciones de loopback previstas. Conexión del cliente local admitido y resultado registrado para política IPv4/IPv6 elegida.

T05 · Fragmentos y concurrencia

Dos sesiones sintéticas firman documentos diferentes con reordenación temporal y reconexión permitida. Completar una y caducar o cancelar la otra.

Cada respuesta valida solo su documento. Caducidad limpia los fragmentos. Reintento de entrega no desencadena segunda firma.

T06 · Protocolo y compatibilidad

Lanzar casos v3 y v4/4.1 con AutoScript y una versión no admitida. Registrar negociación y retorno en un portal controlado.

Se conserva versión negociada en despacho y reintento. La versión no soportada devuelve error explicable sin producir firma.

T07 · NSS

Dos perfiles sintéticos con identidades distintas. Ejecutar Firefox→sistema y sistema→Firefox desde escritorio y navegador, con y sin precarga.

El certificado final pertenece al perfil solicitado. Si se requiere reinicio, aparece una instrucción inequívoca antes de firmar.

T08 · Perfiles y arquitecturas

Firefox nativo y Snap coexistentes, perfil no inicializado y directorio ilegible. Repetir detección de biblioteca en x86-64 y en ARM64 nativo si se anuncia.

Rutas deduplicadas y bases válidas; el perfil no inicializado permanece intacto. Los demás perfiles siguen operativos. Registrar arquitectura JVM/biblioteca.

T09 · Revisión PDF

PDF con una firma, con dos o tres firmas cuyos campos se enumeran en orden distinto de las revisiones, y con modificación posterior.

Se elige revisión firmada máxima, se conserva autoría previa y se explica el estado de la modificación conforme a la política. Contrastar con corpus etiquetado y validador independiente.

T10 · Formatos

Ejecutar CAdES adjunta y separada con su contenido original, XAdES, PAdES, FacturaE, cofirma y contrafirma. Añadir entrada alterada y confianza indeterminada.

Validador independiente informa el estado esperado para cada vector, número de firmas e identidades. Distinguir integridad, confianza y perfil de formato. Conservar informes de detalle.

T11 · Material y privacidad

Ejecutar detector con fixture sintético positivo y línea de lectura PEM benigna. Revisar logs tras fallo de PIN, TLS y documento ilegible. Ensayar en laboratorio la matriz de destinos y redirecciones permitidos y denegados, y los valores de TLS antes y después de migrar preferencias.

El positivo detiene CI y el benigno pasa. El informe y el diagnóstico exportable quedan libres de secretos y datos de identidad personales.

T12 · Composición

Comparar POM efectivo, transitivas, clases del JAR, proveedores cargados, SBOM y escaneo del digest de la imagen DSS.

Cada componente del entregable tiene origen, versión y decisión. Las bibliotecas sombreadas conservan trazabilidad. Cerrar o clasificar los hallazgos según D7.

T13 · Recorrido

Probar escritorio y solicitud web; elegir, revisar, volver, modificar, autorizar y consultar la salida. Probar lote.

Acción principal y destino correctos. Firma local guardada donde se indicó; operación web muestra su estado de entrega separado.

T14 · Recuperación

Simular cancelación en distintos pasos, permisos insuficientes, disco lleno, interrupción en retorno y lote parcial.

Original intacto, estados exactos por documento, código accionable y reintento que conserva la identidad y la semántica del transporte.

T15 · Accesibilidad

Teclado, Orca en el Linux elegido, claro/oscuro, alto contraste, 200 % de texto y seis recursos de idioma. Pilotar con cinco personas.

Foco visible y recuperado, nombres diferenciados, acciones alcanzables y sin recortes críticos. Acta F7 y umbrales de uso del apartado 5.

T16 · Ciclo de paquete

Instalar limpio y actualizar desde la versión anterior en una máquina virtual. Abrir por menú y URI y desinstalar con cliente oficial presente.

Se resuelve el runtime declarado, icono y handler correctos, elección explícita del cliente y conservación de documentos, perfiles y CA ajenas.

T17 · Plataforma y hardware

Ejecutar en cada combinación soportada. En tarjeta de prueba: PIN correcto, cancelado y tarjeta retirada. En macOS: Llavero y Quit con diálogo abierto y cerrado.

Identidad correcta y sesión completa. Adjuntar evidencia nativa y versión del proveedor. Habilitar la variante solo tras pasar, incluida Windows cuando se declare.

T18 · Sede a paquete

Descargar y verificar el paquete candidato, instalar, abrir Firefox y Chromium, invocar desde el portal, autorizar y validar el resultado recibido allí.

Un identificador sintético une solicitud y documento devuelto. Adjuntar digest del instalador, firma de prueba y resultado de validación.

T19 · PDF profesional y legado

Planificar vista previa en varias páginas; probar rotación, tamaños y metadatos XMP. Para módulo heredado soportado ejecutar corpus histórico de lectura/firma.

Marcas en páginas elegidas, preservación de atributos y semántica de firmas previas; compatibilidad especial publicada por formato.

T20 · Rendimiento

Medir arranque, lista de certificados y firma por tamaño y lote en la misma máquina/configuración para línea base, oficial y candidato. Mínimo propuesto de 30 muestras por escenario para el piloto, distinguiendo frío y caliente.

Publicar corpus, mediana, p95 y memoria máxima. Investigar regresión p95 superior al 20 % respecto de la línea propia; corregir o justificar impacto y aceptación antes de promover.

T21 · Servicios

Desplegar WAR en laboratorio, ejecutar ciclo trifásico completo, recuperar y verificar salida, expirar operación y ensayar integración declarada.

Matriz identifica versiones, pre/postfirma, validación y errores. FIRe, Integr@, Javax y Jakarta tienen resultados separados.

T22 · Reproducibilidad

Dos entornos limpios y toolchain fijado generan JAR. Verificar tag, firmas, SBOM, procedencia y checksums de los activos descargados.

JAR reproducible antes de firma externa. Cada paquete tiene digest y trazabilidad de su contenido. Conservar evidencias por activo.

T23 · Retirada

Instalar versión anterior verificada, actualizar al candidato y ensayar restauración. Descargar el manifiesto esperado y comparar tras la publicación.

El usuario puede restablecer un cliente soportado, asociaciones y configuración compatibles. Datos propios preservados. Acta y guía pública de retirada.

T24 · Inventario

Conciliar los 120 registros del anexo con el corte. Buscar equivalencias por contenido cuando el commit no esté en el historial y registrar nuevos PR posteriores por separado.

Una decisión primaria por PR; toda incorporación tiene autoría, paquete, prueba y commit o enlace comunitario. Un cambio descartado conserva su motivo y condición de reapertura.

Matriz mínima del expediente. Generar una fila por combinación realmente prometida de sistema/arquitectura, formato de entrega, navegador y protocolo, almacén, runtime y flujo. Mantener el producto cartesiano completo para los dos recorridos críticos del primer perfil con los almacenes prometidos. En combinaciones adicionales se admite cobertura por pares con justificación y ensayos dirigidos de los casos de alto riesgo (NSS con perfiles coexistentes, homónimos, PDF multifirmado y dispositivo físico). Etiquetar las combinaciones no ensayadas.

Ejecución inicial con las entradas existentes

Desde la raíz del fork, registrar el SHA y preparar una máquina limpia con JDK 8, Maven y las dependencias de CI declaradas. Ejecutar los siguientes comandos por etapa y conservar su salida y código de retorno. La regresión F2 requiere el JAR que genera la etapa Maven. La validación externa y la sesión real de lector llevan sus propias evidencias.

git rev-parse HEAD
make lint test-community smoke interop-selftest
make security-material
make test
mvn -B -Denv=install -pl afirma-simple -am package
bash scripts/f2-regression.sh
make test-accessibility

El F2 existente utiliza un almacén heredado versionado. P05/P10 incorporarán identidades sintéticas efímeras para las nuevas pruebas y comprobarán la salida con el validador. Antes de usar el resultado para el candidato, comprobar el prerrequisito de certificado de prueba de F2, el runtime del ensayo y cualquier omisión del ejecutor. El job de accesibilidad deberá devolver un estado inequívoco cuando le falte una herramienta. Ejecutar después T18 sobre una máquina sin árbol de fuentes. Esta distinción detecta paquetes que construyen correctamente pero omiten un runtime, un manejador de URI o una dependencia nativa.

9. Definition of Done y contrato de evidencias

Puerta

Criterio de promoción

Ensayos principales

Firma del resultado

D1 · Identidad

Tag firmado nuevo, SHA único y versión coherente en producto, metadatos y documentación.

T01

Release

D2 · Construcción

JAR reproducible, activos descargables verificables y componentes efectivos trazados hasta el SBOM.

T12, T22

Build + seguridad

D3 · Firma válida

Corpus por formato con resultados esperados positivos, negativos e indeterminados. Preservación de firmantes previos verificada.

T09, T10; T19/T21 cuando apliquen

QA de firma

D4 · Identidad y consentimiento

Cero discrepancias entre certificado revisado y firmante de salida. Cancelación y cambios de contexto ensayados.

T02, T03, T07, T17

Keystores + QA

D5 · Integración

Trámite sintético completado por canal real con los navegadores declarados. Comprobados alcance de escucha, versión y aislamiento.

T04–T06, T18, T21 según alcance

Integración

D6 · Paquetes

Cada combinación anunciada supera instalación, actualización, coexistencia y desinstalación.

T08, T16–T18, T23

Empaquetado

D7 · Seguridad y privacidad

Detectores activos y capaces de fallar. Corregidos los hallazgos críticos o altos explotables del producto o la cadena de release. Clasificación de falsos positivos con evidencia, responsable y caducidad. Escaneado el digest de la imagen usada.

T04, T05, T11, T12

Seguridad

D8 · Accesibilidad

Teclado, lector, temas y escala permiten completar los recorridos críticos. Sesión fechada sobre el candidato y resolución de impedimentos.

T13–T15

UX + QA

D9 · Operación

Originales preservados, errores recuperables y resultados por documento. Rendimiento dentro del criterio de T20 o excepción razonada de rendimiento aceptada expresamente.

T14, T19, T20

Producto + soporte

D10 · Distribución y mantenimiento

Descarga verificada, instrucciones y límites publicados, revisión de aportaciones externas y simulacro de retirada superado.

T01, T18, T22–T24

Release + mantenimiento

Cada resultado lleva uno de cuatro estados: PASA, FALLA, OMITIDO o NO APLICA. NO APLICA exige declarar la exclusión en la matriz antes del ensayo y verificar la coherencia con lo anunciado. OMITIDO, falta de hardware o un timeout dejan pendiente una puerta aplicable. La decisión final exige todas las puertas aplicables con evidencia y cero defectos abiertos de identidad, integridad o consentimiento. Se conservará el informe aun cuando el candidato se descarte.

Formato propuesto para un resultado. Este ejemplo representa una prueba pendiente y no atribuye una ejecución a la candidata.

candidato:
  tag: pendiente
  commit: pendiente
  artefacto: paquete-deb
  sha256: pendiente
prueba:
  id: T18
  puerta: D5
  plataforma: pendiente
  navegador_y_version: pendiente
  protocolo: pendiente
  almacen: perfil-nss-sintetico
  validador_y_politica: pendiente
resultado:
  estado: OMITIDO
  motivo: pendiente de ejecutar sobre el paquete descargado
  informe: null
  responsable: QA de integración
  fecha: null

El expediente enlaza los resultados con el manifiesto de activos y agrega por puerta. Registrar por separado el digest de cada JAR, paquete e imagen. Quien revisa D3/D4 puede recorrer desde el identificador de vector a la firma sintética, su validación independiente y el certificado esperado. Quien revisa D2/D10 debe poder repetir la verificación sin acceder al entorno productor. Conservar con la publicación las evidencias mínimas que serían irrecuperables tras la expiración de artefactos de CI.

10. Migración, promoción y vuelta atrás

Configuración existente. Inventariar instalación oficial, manejador de URI y preferencias previas. Preservar idioma, proveedor y decisiones de accesibilidad compatibles. La primera ejecución explica qué instalación se está usando y pide elección para cambiar asociaciones. Reutilizar referencias de perfil válidas y solicitar reselección si son ambiguas. P09 comprobará que dos instalaciones pueden coexistir y que reparar o desinstalar una conserva las asociaciones y certificados ajenos.

Secuencia de publicación. El responsable identifica el último paquete verificado para retorno, registra versiones y digest, y hace un ensayo en borrador. QA ejecuta T18 y T23 contra los paquetes descargados. Seguridad verifica tag, firmas, SBOM y procedencia por una vía independiente. Producto revisa la matriz de soporte y las notas. Release promueve los activos que pasaron, comprueba los hashes servidos y publica matriz, notas, instrucciones de verificación y vías de recuperación. Si la única release comunitaria anterior es la prerelease histórica advertida, la guía debe ofrecer el canal oficial probado como alternativa de recuperación; ensayar también el restablecimiento del manejador.

Incidente y retirada. Quien detecte identidad incorrecta, integridad dudosa, pérdida de documentos o discordancia de digest pide detener la distribución de la variante afectada. Release congela la promoción, identifica activos y combinaciones afectados, conserva las evidencias, publica aviso y guía de recuperación. Restaurar una instalación compatible, verificar asociaciones y ejecutar una firma sintética. El arreglo genera otro candidato y vuelve a abrir las puertas afectadas. Una operación administrativa ya enviada se contrasta con el justificante de la sede.

Evolución y retirada de legado. Los PR ligados a applet, JNLP, XP/Vista, iPad o proveedores específicos conservan una decisión en el anexo. Antes de retirar rutas todavía distribuidas hay que inventariar consumidores, probar el camino alternativo y publicar la transición. Un cambio destinado a develop del CTT se reevalúa sobre esa rama antes de decidir un backport de master.

11. Riesgos y decisiones del primer hito

Riesgo o decisión

Señal que inicia la acción

Responsable y resolución

Las revisiones divergen durante la implementación

Cambia master/develop o se fusiona un PR de la lista

P15 compara la nueva implementación y reutiliza pruebas antes de portar código. P01 fija un nuevo corte cuando proceda.

No puede demostrarse la identidad del borrador anterior

Faltan manifiesto, firma o digest reproducible

P11 prepara activos nuevos desde el SHA elegido. Los binarios históricos mantienen su descripción y trazabilidad.

El JAR incluye un proveedor heredado

El escaneo de clases o la ejecución muestran código no explicado por el inventario

P06 caracteriza uso, licencia y riesgo. Abrir migración focalizada y hacerla bloqueante si afecta D7.

Falta acceso a DNIe, macOS, lector o sede

H1 carece de responsable o entorno reservado

Producto delimita soporte en la matriz y programa laboratorio. Para una prestación comprometida, posponer esa variante hasta disponer del acta.

Coste de validar todas las variantes

Se amplían combinaciones de paquetes, arquitecturas o navegadores

Producto elige un primer paquete para Arch y documenta el orden de extensión. Mantener el núcleo de pruebas por plataforma anunciada.

La métrica p95 o el tema nuevo empeoran el uso

T15/T20 registran impedimento o regresión relevante

P08 revierte el tema opcional si procede. P14 compara el mismo corpus antes y después y documenta el impacto.

Servicio institucional o dependencia externa inaccesibles

Falta red autorizada, instancia de prueba o repositorio de dependencia confiable

P13 publica el alcance verificado por nivel y la condición de reanudación. Los ensayos locales continúan con datos sintéticos.

Primer lote de tareas listo para abrir: fijar la matriz y el manifiesto de corte (P01), añadir el fixture de certificados homónimos con fila descartada (P02), caracterizar despacho v3 y reconexión fragmentada (P03), crear el PDF con orden de campos permutado (P05) y añadir el par de fixtures benigno/positivo del detector (P06). Cada tarea produce evidencia revisable sin esperar a la publicación.

Anexo A. Disposición de los 120 PR y trazabilidad al trabajo

El estado es el del corte del 7 de diciembre de 2026. La columna «Destino» asigna un responsable técnico primario mediante el paquete del apartado 6. «Verificación» designa el ensayo que comprueba la decisión; en propuestas archivadas T24 registra la justificación y las condiciones para reabrirlas. Una corrección ya presente genera una prueba de preservación cuando corresponde. Los resultados de prueba están pendientes de ejecución sobre la futura candidata.

Abiertos (42)

PR oficial

Destino

Verificación

Decisión de implementación

#607

P04

T07

Portar con sus pruebas. Verificar el almacén que realmente aporta la identidad en las dos direcciones y en los dos puntos de entrada.

#605

P05

T09

Adoptar selección por revisión máxima y añadir corpus PDF multifirmado con orden de campos permutado.

#604

P03

T04

Adaptar los dos listeners. Ensayar IPv4/IPv6 según contrato y mantener aparte la regresión v3 de #562.

#597

P05

T09

Actualizar ambos POM juntos tras ejecutar corpus de validación y renderizado. El fork sigue en 2.0.25.

#596

P06

T12

Superado en este módulo: el fork ya declara 20260814. Verificar resolución efectiva y evitar retroceder a 20260719.

#595

P06

T12

Superado en este módulo: el fork ya declara 20260814. Verificar resolución efectiva y evitar retroceder a 20260719.

#594

P06

T12

Superado en este módulo: el fork ya declara 20260814. Verificar resolución efectiva y evitar retroceder a 20260719.

#590

P15

T24

Propio. Usarlo como trazabilidad histórica y extraer cambios pequeños con pruebas desde la rama destino.

#586

P12

T17

Para macOS, portar la solución final de develop y probar Quit con sesión activa, cancelada y acabada.

#578

P12

T17

Evaluar en macOS nativo con identidad y clave privada, cambios de confianza y cancelación del Llavero.

#575

P09

T08

Combinar con #435 en ElfParser. Medir en ARM64 real y comprobar que la arquitectura de la biblioteca coincide con la JVM.

#570

P02

T02

Cubierto por la eliminación del alias nulo en KeyStoreUtilities. Añadir el fixture al selector y mantener separado el fallo de índices.

#566

P07

T02

Adoptar búsqueda y pruebas del modelo visible en seis idiomas. Conservar selección por identidad y aplicar el criterio de #567.

#563

P09

T16

Comprobar el nombre exacto de icono dentro del DEB final y su resolución desde el escritorio. Corregir el origen de empaquetado.

#562

P03

T06

Recuperar la versión negociada. El parche fija 3 globalmente en esa clase; añadir casos de v3 y coexistencia con v4.

#558

P12

T19

Portar por etapas solo tras inventariar módulos construidos y consumidores. develop ya retira referencias a JApplet.

#554

P09

T08

Combinar rutas multiarch con #575. Declarar únicamente arquitecturas cuya carga NSS se pruebe realmente.

#553

P04

T08

Unificar configurador y reparación con #487/#490. Conservar exclusión de perfiles aún sin NSS de #556.

#547

P03

T11

Revisar destinos de servicios remotos con política común, validación de redirecciones y pruebas de destinos admitidos. Una consulta DNS inicial es insuficiente.

#546

P03

T11

Comparar con el diagnóstico del fork cuando se desactiva TLS estricto. Añadir avisos faltantes sin identificar al titular ni el documento.

#545

P03

T05

Diseñar estado por sesión lógica y probar varias conexiones durante una firma, además de firmas concurrentes.

#544

P03

T05

Integrar solo diferencias con los validadores locales del fork y probar compatibilidad de sesiones antiguas y actuales.

#543

P03

T11

Conservar contextos TLS y preferencia estricta del fork. Revisar proveedores y suites admitidas antes de simplificar algoritmos.

#541

P06

T11

Los dos CertUtil ya usan SecureRandom para seriales. En RestoreConfigFirefox queda Random. Para temporales, preferir creación atómica con permisos adecuados.

#525

P12

T17

Evaluar en runner macOS el reemplazo y la reversión de la aplicación sin borrar preferencias, identidades ni confianza de usuario.

#490

P04

T08

Aprovechar la corrección específica de reparación Linux al compartir descubrimiento de perfiles con #553/#487.

#487

P04

T08

Reaprovechar las rutas XDG, nativa y Snap en un único descubridor para instalación y reparación.

#435

P09

T08

Duplicado funcional parcial de #575 en archMatches, con base develop. Una sola corrección y matriz ARM64.

#434

P12

T19

Adoptar como función avanzada tras estabilizar PDF. Probar rangos, repetición de páginas y coincidencia con previsualización.

#417

P05

T10

Probar fechas XML con Z y desfases positivos y negativos, comparando el instante y su presentación local.

#387

P09

T16

Establecer dependencia de runtime compatible solo en el paquete que lo requiere. Probar instalación limpia sin Java previo y sin conexión durante el trámite.

#377

P12

T20

Perfilar XmpHelper con PDF grandes, contrastar #376 y verificar que se conserva la fecha original y la memoria admisible.

#367

P04

T08

Unificar con #313/#494 el manejo de directorios ilegibles. Un directorio inaccesible no debe impedir el uso de los restantes.

#351

P12

T19

Restringido a la UI standalone heredada. Compilar ese perfil si se soporta y portar solo el tratamiento de excepción necesario.

#314

P03

T11

Contrastar TLS 1.2 con la política actual de ambos extremos. Reutilizar pruebas de negociación del fork.

#313

P04

T08

Convertir el directorio que no se puede listar en fixture común con #367. Comprobar siguiente ruta válida.

#312

P04

T08

Añadir Firefox ESR al ensayo de detección de Debian y derivadas. Evitar rutas específicas si basta el buscador compartido.

#268

P09

T16

Actualizar instrucciones de Fedora solo con el nombre y método de instalación verificados para el RPM efectivamente distribuido.

#239

P03

T06

Añadir caso de cabeceras para respuesta de error en el canal mantenido y aplicar solo si sigue generando un mensaje mal formado.

#82

P11

T01

Verificar propiedad, disponibilidad y política del endpoint de actualización del fork. Un canal comunitario requiere identidad y versiones propias.

#55

P07

T13

Recuperar las traducciones válidas por clave actual, con prueba de placeholders y glosario. Evitar reemplazos masivos de ficheros.

#2

P12

T24

Archivar la vía JNLP. Extraer exclusivamente el requisito de lote si hay consumidores y cubrirlo mediante el protocolo mantenido.

Fusionados (40)

PR oficial

Destino

Verificación

Decisión de implementación

#564

P09

T16

El archivo de control coincide con el resultado del PR. Añadir verificación del DEB construido y conservar una sola Description.

#561

P02

T02

Función presente. Dos ficheros idénticos y la diferencia del tercero está fuera del filtrado. Conservar pruebas de clave simétrica y alias nulo.

#556

P04

T08

Heredado. Preservar el control de almacén NSS inicializado al introducir multiperfil.

#555

P09

T16

Heredado. Verificar apertura de afirma: después de una instalación limpia en Firefox actual.

#552

P09

T16

Heredado. Comprobar Depends/Recommends y metadatos en el paquete generado.

#542

P06

T11

Heredado y modificado después. Mantener el constructor XML seguro y probar que todos los consumidores pertinentes lo usan.

#497

P14

T13

Heredado. Probar preferencia persistida y valor efectivo después de actualizar desde un perfil anterior.

#481

P14

T23

Documentación histórica. Mantener el crédito y actualizar enlaces y versión en el README comunitario.

#364

P06

T12

Cambio histórico de xmlsec. Usar inventario efectivo de módulos y vectores XML del candidato; no fijar la versión antigua del PR.

#363

P06

T12

Cambio histórico de xmlsec. Usar inventario efectivo de módulos y vectores XML del candidato; no fijar la versión antigua del PR.

#362

P06

T12

Cambio histórico de JSON. Verificar la resolución de cada módulo con el POM vigente. En #328 GitHub devuelve lista de archivos vacía en el cotejo actual.

#361

P06

T12

Cambio histórico de JSON. Verificar la resolución de cada módulo con el POM vigente. En #328 GitHub devuelve lista de archivos vacía en el cotejo actual.

#360

P06

T12

Cambio histórico de JSON. Verificar la resolución de cada módulo con el POM vigente. En #328 GitHub devuelve lista de archivos vacía en el cotejo actual.

#328

P06

T12

Cambio histórico de JSON. Verificar la resolución de cada módulo con el POM vigente. En #328 GitHub devuelve lista de archivos vacía en el cotejo actual.

#297

P09

T16

Heredado. Conservar test CLI Linux con nombres, rutas y parámetros que contengan espacios.

#286

P05

T10

Heredado. Verificar MimeType de CAdES en firma y cofirma y que el validador preserva los atributos.

#285

P03

T11

Heredado. Revisar interacción de dominios admitidos, preferencias migradas y TLS estricto del fork.

#236

P06

T12

Cambio histórico de xmlsec. Usar inventario efectivo de módulos y vectores XML del candidato; no fijar la versión antigua del PR.

#235

P03

T06

Dependencia WebSocket histórica. Ensayar el canal real con la resolución actual y las versiones de AutoScript soportadas.

#218

P06

T12

Cambio histórico de xmlsec. Usar inventario efectivo de módulos y vectores XML del candidato; no fijar la versión antigua del PR.

#131

P14

T23

Heredado. Comprobar los enlaces de documentación en cada release.

#116

P12

T17

Heredado. Mantener una JVM alternativa en matriz solo si se promete soporte explícito.

#93

P12

T19

Heredado. Probar rotación y posición de la marca visible junto con la futura selección de páginas.

#91

P04

T08

Heredado. Usar como caso multilib en el trabajo de detección #554/#575.

#81

P11

T01

Heredado. Diferenciar la política de actualización oficial de la comunitaria y probar retorno en caso de servicio indisponible.

#68

P12

T19

Heredado. Mantener firma visible y previsualización como base de #434.

#59

P05

T10

Heredado. Incluir OOXML y ODF por CLI si figuran entre los formatos anunciados.

#58

P14

T14

Heredado. Conservar pruebas de mensajes de protocolo y vista previa antes del rediseño.

#54

P14

T14

Heredado. Asociar código de error, acción recuperable y lenguaje ciudadano en los resultados.

#52

P07

T13

Heredado. Probar selección múltiple, cancelación parcial y resultado por fichero.

#22

P05

T09

Heredado. Añadir PDF con firmas previas al corpus de no regresión.

#14

P12

T20

Heredado. Probar documentos grandes en el camino de invocación aún soportado y registrar límite de memoria.

#12

P01

T01

Heredado. Verificar en CI que el perfil de release construye tanto cliente como configurador.

#11

P08

T15

Heredado. Incluir escalado en Linux/macOS con fuentes del sistema en el piloto visual.

#10

P04

T08

Heredado. Mantener fixture multilineal de pkcs11.txt y compatibilidad NSS.

#9

P15

T24

Histórico de exclusiones Git. Mantener las exclusiones actuales y los controles positivos sobre activos publicados.

#8

P09

T16

Heredado. Probar instalación y retirada de la CA de canal local en Linux/macOS sin tocar otras autoridades.

#6

P04

T08

Heredado. La prueba moderna es descubrir NSS y SQLite en la matriz vigente, incluida ARM64.

#5

P05

T10

Heredado. Mantener identificación de Office antiguo en los formatos de entrada que se anuncien.

#3

P05

T10

Heredado. Probar resultado XML completo de lote antes de consumirlo.

Cerrados sin fusión (38)

PR oficial

Destino

Verificación

Decisión de implementación

#603

P06

T11

Cubierto en el punto notificado por SecureXmlBuilder. Añadir prueba de rechazo de entrada no admitida en el recorrido OOXML.

#589

P11

T22

Propio. Mantener inventario legal y técnico de los binarios heredados asociado al SBOM del paquete final.

#588

P06

T11

Propio. Verificar que todas las rutas de extracción del fork usan el control central y conservan sus pruebas. Evitar arrastrar el historial del PR.

#587

P06

T11

Propio. Verificar que todas las rutas de extracción del fork usan el control central y conservan sus pruebas. Evitar arrastrar el historial del PR.

#585

P11

T22

Propio y ancestral. Exigir reproducción del JAR del candidato en dos entornos y publicar los hashes.

#584

P06

T11

Propio y ancestral. Conservar el endurecimiento XML y comprobar la cobertura de cada punto de entrada.

#583

P06

T12

Propio y ancestral. BC 1.86 está declarado. Cerrar la verificación sobre el JAR y proveedores realmente cargados.

#577

P15

T24

Propio. Conservar motivos de omisión y convertir las pruebas obligatorias omitidas en un fallo de release.

#573

P06

T12

Propio. La migración del fork ha avanzado a 1.86 y CTT develop tiene su propia línea. Portar vectores útiles por separado.

#569

P05

T10

Archivar el cambio literal. CTT ha retirado el soporte explícito en develop; planificar migración de clientes heredados y pruebas con datos históricos.

#568

P08

T15

Piloto FlatLaf opcional. Separar tema, funcionalidad de diálogos y eliminación de código; evaluar accesibilidad en Linux/macOS.

#567

P02

T02

Recuperar la corrección de identidad como P0. El patrón de desalineación continúa en el selector del fork pese al cierre oficial.

#494

P04

T08

Evaluar con #367/#313 para ruta NSS y probar por separado ficheros ilegibles en el plugin de huella.

#491

P09

T16

Validar el archivo .desktop realmente instalado, icono, categorías e invocación URI. Aplicar solo cambios aún necesarios.

#483

P12

T24

Aplazar hasta definir soporte específico para SAT de México. Requerir demanda y diseño de custodia para exportación de claves.

#392

P09

T16

Validar el archivo .desktop realmente instalado, icono, categorías e invocación URI. Aplicar solo cambios aún necesarios.

#376

P12

T20

Usar como alternativa de medición a #377. Escoger implementación por equivalencia de metadatos y perfilado.

#327

P06

T12

Bump antiguo de JSON. Comprobar la versión efectiva; evitar introducir versiones previas a la del fork.

#326

P06

T12

Bump antiguo de JSON. Comprobar la versión efectiva; evitar introducir versiones previas a la del fork.

#315

P09

T16

Probar arranque desde KDE con RPM limpio y el intérprete del lanzador generado. Parche condicionado a reproducir el fallo.

#249

P12

T24

Archivar Windows XP/Vista fuera de la matriz propuesta. No asumir mantenimiento de plataformas por compatibilidad histórica.

#242

P12

T19

Verificar compilación de fuentes con codificación explícita y caracteres acentuados en un entorno limpio.

#241

P12

T17

Probar compilación y resolución del proveedor Ceres en el módulo soportado antes de portar una corrección de paquete histórica.

#232

P09

T16

Conservar como prueba de argumentos con espacios en CLI; regenerar los instaladores desde fuente en vez de copiar tarballs antiguos.

#206

P05

T09

Bump PDFBox 2.0.24 superado por 2.0.25 en el fork. Canalizar la actualización por #597.

#184

P09

T08

Validar equivalencia amd64/x86_64 en la detección actual junto con #435/#575.

#157

P06

T12

Actualización histórica de JUnit. El padre declara 4.13.2; verificar módulos heredados activos y evitar fijar 4.13.1.

#156

P06

T12

Actualización histórica de JUnit. El padre declara 4.13.2; verificar módulos heredados activos y evitar fijar 4.13.1.

#155

P06

T12

Actualización histórica de JUnit. El padre declara 4.13.2; verificar módulos heredados activos y evitar fijar 4.13.1.

#154

P06

T12

Actualización histórica de JUnit. El padre declara 4.13.2; verificar módulos heredados activos y evitar fijar 4.13.1.

#118

P12

T24

Mantener únicamente si se anuncia integración iPad; probar capacidades del cliente y evitar depender de heurísticas antiguas.

#67

P12

T19

Cerrado sin merge como PR, pero la punta está en el historial del fork. Conservar pruebas de imagen y marca visible; evolución en #68.

#64

P12

T19

Cerrado sin merge como PR, pero la punta está en el historial del fork. Conservar pruebas de imagen y marca visible; evolución en #68.

#28

P05

T10

Convertir el caso XAdES internamente separado en fixture si pervive el consumidor. Revisar serialización actual antes de tocar JavaScript heredado.

#13

P04

T07

Probar formato SQL de NSS con Chromium y Firefox. Unificar el caso con el trabajo de aislamiento #607.

#7

P12

T19

Recuperar un vector de descifrado para consumidores heredados. Evitar cambiar el transporte vigente por un arreglo de miniapplet.

#4

P10

T10

Recuperar solo pruebas deterministas o clasificadas por hardware/red. Documentar las omitidas.

#1

P05

T10

Probar error de proveedor ausente en ODF y devolver un diagnóstico accionable si sigue soportado.

Anexo B. Fuentes para ejecutar y revisar

Informe comparativo precedente, decisiones y referencias de código

Prototipo de interacción local con identidades ficticias

Árbol comunitario auditado · Master oficial · Develop oficial · Descargas oficiales por plataforma

Estado histórico F0–F10 · F7 y hoja Orca · Laboratorio trifásico · FIRe e Integr@

Objetivos Make existentes · Construcción y F2 · Interoperabilidad · Publicación

Run de CI del corte · Run Interop de push · Run programado de imagen DSS

DSS de la Comisión Europea, política e informes de validación · ETSI EN 301 549 v3.2.1, requisitos para software · WCAG2ICT, guía no normativa · WCAG 2.2 para el portal

NIST SSDF, prácticas de desarrollo seguro · SLSA, referencia para procedencia de compilaciones

Las referencias externas orientan la selección de controles. Una afirmación de conformidad, certificación o interoperabilidad institucional requiere su propio alcance y evidencia.
