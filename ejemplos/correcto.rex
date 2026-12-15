node n;
string nombre = "rex";
bool activo = true;
int a = 3;
int b = 4;
int total;
total = a + 2 * b;

/* acceso a nodos */
if (total < 20) {
    total = n.valor ** 2;
} else {
    total = n->siguiente;
}

while (total > 0) {
    total = total - 1;
}
return total;
