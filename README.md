# Prêt'Matos
Prérequis : Java 21, Docker.
1. Oracle : `docker compose up -d --wait`
2. Construire : `./mvnw package`
3. Lancer : `java -jar target/pretmatos-0.0.1-SNAPSHOT.jar --spring.profiles.active=oracle`
4. Ouvrir : http://localhost:8080
5. Changer la durée max (ex. 5 jours) : ajouter `--pretmatos.emprunts.duree-max-jours=5` à la commande 3
6. Vérifier (6 jours avec 5 max : 422) : `curl -i -X POST localhost:8080/api/emprunts -H 'Content-Type: application/json' -d '{"materielId":1,"emprunteur":"Test","dateEmprunt":"2027-01-04","dateRetourPrevue":"2027-01-10"}'`
