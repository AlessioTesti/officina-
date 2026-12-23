# Officina

API REST in Quarkus per gestire i veicoli che si trovano in un'officina: arrivo dei veicoli, cambio di stato della lavorazione, storico di ogni veicolo, veicoli presenti in un certo giorno ed export in Excel dei veicoli presenti oggi.

Il progetto si trova nella cartella `officina`.

## Requisiti

- Java 21 o superiore
- PostgreSQL

Maven non serve installarlo: il progetto contiene il Maven Wrapper (`mvnw`).

## 1. Creare il database

1. Collegarsi a PostgreSQL (ad esempio con pgAdmin) ed eseguire:
   ```sql
   CREATE DATABASE officina;
   ```
2. Collegarsi al database `officina` appena creato ed eseguire tutto il contenuto del file `officina/schema_officina.txt`, che crea le tabelle `owner`, `vehicle` e `repair`.

Attenzione: lo script inizia con `DROP TABLE`, quindi se viene rieseguito cancella le tabelle e i dati presenti.

## 2. Configurare il collegamento

Utente e password di PostgreSQL non sono scritti nel codice: vengono letti dalle variabili d'ambiente `DB_USER` e `DB_PASSWORD`. Se non sono impostate, per entrambe si usa `postgres`.

In PowerShell, prima di avviare l'applicazione:

```powershell
$env:DB_USER="postgres"
$env:DB_PASSWORD="la_propria_password"
```

L'indirizzo del database è in `officina/src/main/resources/application.properties`:

```properties
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/officina
```

## 3. Avviare l'applicazione

Dalla cartella `officina`:

```shell
./mvnw quarkus:dev
```

Su Windows dal Prompt dei comandi:

```shell
mvnw.cmd quarkus:dev
```

L'applicazione parte su `http://localhost:8080`. All'avvio controlla che le tabelle del database corrispondano alle classi Java: se il database non è stato creato correttamente si ferma con un errore.

## Pagina web

Oltre alle API c'è una pagina, all'indirizzo `http://localhost:8080/home`, per usare l'applicazione dal browser: elenco dei veicoli presenti con il cambio di stato, registrazione di un nuovo veicolo, storico per targa, veicoli presenti in un giorno e download dell'Excel.

## Stati di lavorazione

Un veicolo passa da questi stati, sempre in quest'ordine e senza saltarne nessuno:

| Stato | Significato | Data impostata in automatico |
|---|---|---|
| `arrived` | arrivato | data di arrivo |
| `accepted` | accettato | |
| `inspected` | guardato | |
| `in_progress` | in lavorazione | data di inizio lavorazione |
| `ready` | pronto | data di fine lavorazione |
| `picked_up` | ritirato | data di ritiro |

Un veicolo è in officina finché non viene ritirato. Dopo il ritiro può tornare: ogni ingresso viene salvato e compare nello storico.

## API

| Metodo | Indirizzo | Cosa fa |
|---|---|---|
| GET | `/repairs` | veicoli presenti ora in officina |
| POST | `/repairs` | registra l'arrivo di un veicolo (stato `arrived`) |
| PUT | `/repairs/{targa}/status` | passa il veicolo allo stato successivo |
| GET | `/repairs/{targa}` | storico di tutti gli ingressi di un veicolo |
| GET | `/repairs/day/{giorno}` | veicoli presenti in officina in un giorno |
| GET | `/export` | scarica il file Excel dei veicoli presenti oggi |

Le API ricevono e restituiscono JSON. Gli esempi qui sotto usano `curl` da Git Bash; in alternativa si può usare Postman.

### Veicoli presenti ora

```shell
curl http://localhost:8080/repairs
```

Ogni elemento contiene targa, dati del proprietario, stato e date:

```json
[
  {
    "id": 1,
    "vehicle": {
      "id": 1,
      "licensePlate": "AB123CD",
      "owner": { "id": 1, "firstName": "Mario", "lastName": "Rossi", "phone": "3331234567" }
    },
    "status": "in_progress",
    "arrivedAt": "2026-12-20T09:30:00",
    "workStartedAt": "2026-12-20T11:00:00",
    "workEndedAt": null,
    "pickedUpAt": null
  }
]
```

### Arrivo di un veicolo

```shell
curl -X POST http://localhost:8080/repairs -H "Content-Type: application/json" -d '{"licensePlate":"AB123CD","firstName":"Mario","lastName":"Rossi","phone":"3331234567"}'
```

- Tutti i campi sono obbligatori. La targa viene salvata in maiuscolo.
- Se la targa è già registrata, il veicolo viene associato al proprietario indicato.
- Risponde `201` se il veicolo è stato registrato, `400` con un messaggio se i dati non sono validi o se il veicolo è già in officina.

### Cambio di stato

```shell
curl -X PUT http://localhost:8080/repairs/AB123CD/status -H "Content-Type: application/json" -d '{"status":"accepted"}'
```

Risponde `200` se lo stato è stato cambiato, `400` con un messaggio se lo stato non è quello successivo o se il veicolo non è in officina.

### Storico di un veicolo

```shell
curl http://localhost:8080/repairs/AB123CD
```

Restituisce tutti gli ingressi del veicolo, dal più vecchio al più recente. Se la targa non esiste restituisce una lista vuota.

### Veicoli presenti in un giorno

```shell
curl http://localhost:8080/repairs/day/2026-12-20
```

La data va scritta nel formato `anno-mese-giorno`; con una data non valida la risposta è `404`. Un veicolo ritirato in quel giorno conta come presente.

### Export Excel

Aprire nel browser `http://localhost:8080/export`, oppure:

```shell
curl -o veicoli.xlsx http://localhost:8080/export
```

Scarica il file `veicoli_<data>.xlsx` con i veicoli presenti oggi, compresi quelli ritirati oggi. Se non ci sono veicoli la risposta è `204` e non viene scaricato nessun file.

## Struttura del progetto

```
officina/src/main/java/officina/database/
├── persistence/
│   ├── entity        classi Owner, Vehicle, Repair (le tabelle)
│   └── repository    query al database
├── service           regole dell'officina e creazione del file Excel
└── web               API REST e pagina web

officina/src/main/resources/templates/home.qute.html   pagina web
```

## Come è stato realizzato

- **Codice Java** (entity, repository, service, API REST, export Excel), schema del database e configurazione: ripresi da vecchi progetti e , realizzato una parte con Russo.
- **Pagina web** (HTML e CSS di `home.qute.html`): grafica nuova, scritta completamente con Claude.
