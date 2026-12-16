/* Ciclos, ámbitos anidados y nodos */
node cabeza;
node siguiente;
int contador = 0;
int limite = 5;
bool listo = false;

while (contador < limite) {
    int paso = 1;
    contador = contador + paso;
    if (contador == limite) {
        int local = 100;
        listo = true;
        cabeza = cabeza->enlace;
    } else {
        int local = 10;
        siguiente = cabeza.dato;
    }
}

{
    int contador = 42;
    limite = contador + 8;
}

return limite;
