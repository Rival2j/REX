// Tipos numéricos, promoción y precedencia aritmética
lilint chico = 10;
int mediano = 500;
biggie grande = 5000000000;
float decimal = 2.5;
double preciso = 1.0;

char inicial = 'R';
string saludo = inicial;
saludo = "hola rex";

double resultado = (chico + mediano) * decimal - 4.0 / 2.0 + 2 ** 3 ** 2;
preciso = grande + resultado;

bool iguales = false;
if (saludo == "hola rex") {
    iguales = true;
}
return preciso;
