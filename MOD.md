# Day Counter Mod

**Fabric Loader:**  >=0.19.2

## Mod

Un mod que cuenta el numero de dias que han transcurrido en el juego.
Cuando entras al juego debe activarse la **Animacion del Day Counter**
Cuando inicia un nuevo dia debe activarse la **Animacion del Day Counter**

**Animacion de Day Counter:** Titulo grande que sale centrado en la pantalla que dice "Day X"

Al presionar una tecla configurable en el menu de controles, debe hacer toggle al **Calendario**

## Calendario

El calendario es un cuadrado que aparece en la esquina superior izquierda, el cual muestra el mes actual, es un calendario configurado por meses y asume que el primer dia es el primero de enero

**Layout:**

1. Debe mostrar un header con el nombre del mes centrado
2. Abajo del nombre del mes deben aparecer 4 filas representando los dias del mes
3. Los dias que ya pasaron deben verse con un 70% de opacidad
4. El dia actual debe verse highlighted
5. Los siguientes dias deben verse con normalidad

**Estilo:**

- **Border Radius:** 8px