Sonaro - App de E-commerce para Instrumentos Musicales

Sonaro es una aplicación Android nativa, desarrollada en Kotlin, que implementa una tienda online completa para la venta de instrumentos musicales. 
La aplicación cuenta con un sistema de autenticación robusto, un catálogo de productos dinámico y un panel de administración para la gestión de inventario y usuarios.

Características Principales
La aplicación distingue entre dos tipos de usuarios: clientes y administradores, ofreciendo una experiencia y herramientas diferentes para cada uno.
Funcionalidades para Clientes
•Registro y Login Automático: Un usuario puede crear una cuenta y la aplicación inicia su sesión automáticamente, redirigiéndolo al catálogo de productos para una experiencia de bienvenida fluida.
•Catálogo de Productos: La pantalla principal (ProductListActivity) muestra todos los productos disponibles en tarjetas con un diseño moderno.
•Detalle de Producto con Galería: Al hacer clic en un producto, se accede a una pantalla de detalle (ProductDetailActivity) que muestra toda la información y una galería de imágenes deslizable (carrusel) para ver el producto desde diferentes ángulos.
•Carrito de Compras: Los usuarios pueden añadir productos al carrito desde la lista o la pantalla de detalle. La pantalla del carrito (CartActivity) permite ver los productos, modificar las cantidades o eliminarlos.
•Navegación Intuitiva: Se utiliza un footer persistente (BaseActivity) en las pantallas principales para facilitar la navegación entre el catálogo, el perfil y el carrito.

Funcionalidades para Administradores:
•Detección de Rol: La aplicación detecta automáticamente si el usuario tiene el rol de "admin" al iniciar sesión y muestra botones adicionales en la pantalla de perfil.
•Panel de Administración (Inventario "Todo-en-Uno"):◦La pantalla AdminPanelActivity funciona como un centro de control para el inventario.
    ◦Presenta un formulario integrado en la parte superior para agregar o modificar productos.
    ◦Justo debajo, muestra una lista de todos los productos existentes, con botones para Editar o Eliminar cada uno.
    ◦Al pulsar "Editar" en un producto de la lista, sus datos se cargan automáticamente en el formulario superior para una edición rápida.
    ◦Permite la selección y subida de múltiples imágenes al crear o modificar un producto.
•Gestión de Usuarios:
    ◦Desde el perfil, el administrador puede acceder a una pantalla (UserListActivity) que muestra una lista de todos los usuarios registrados.
    ◦Permite crear nuevos usuarios, asignándoles un rol ("admin" o "user") a través de un formulario dedicado (AddUserActivity).
    ◦Incluye la funcionalidad para eliminar usuarios y modificar su rol directamente desde la lista (implementación futura en la lógica de los botones).
Estructura del Proyecto:
El código está organizado en los siguientes paquetes principales:
•com.example.sonaronoofi: Contiene las Activities (las pantallas de la aplicación).
•com.example.sonaronoofi.network: Contiene todo lo relacionado con la comunicación con la API.
   ◦ApiClient.kt: Configura Retrofit y las dos URLs base (una para auth y otra para el resto de la API).
   ◦...ApiService.kt: Interfaces que definen los endpoints de la API.
   ◦models.kt: El "diccionario" de la aplicación. Contiene todas las clases de datos (data class) que mapean las respuestas JSON de la API.
•com.example.sonaronoofi.ui.adapter: Contiene los RecyclerView.Adapter que se encargan de "pintar" las listas de productos, usuarios, etc.
Tecnologías y Librerías Utilizadas:
•Lenguaje: Kotlin
•Arquitectura: Basada en Activity con ViewBinding para la conexión segura con las vistas.
•UI y Diseño:
  ◦Material Design 3: Para componentes visuales modernos (MaterialButton, TextInputLayout, CardView).
  ◦ConstraintLayout: Para la creación de layouts flexibles y adaptables.
•Red (Networking):
  ◦Retrofit: Para realizar llamadas a la API REST de forma declarativa.
  ◦OkHttp (Logging Interceptor): Para depurar las llamadas a la API, mostrando peticiones y respuestas en el Logcat.
  ◦Gson: Para la serialización y deserialización de objetos JSON a clases de Kotlin.
•Imágenes:◦Glide: Para la carga, cacheo y visualización eficiente de imágenes desde URLs.
•Concurrencia:◦Kotlin Coroutines: Para gestionar las operaciones en segundo plano (como las llamadas a la API) sin bloquear la interfaz de usuario.




