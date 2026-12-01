# TawsilFood — Development Roadmap

**Période :** 13–24 novembre 2026  
**Développeur :** un seul développeur  
**Livraison :** 24 novembre 2026  
**Référence fonctionnelle et technique :** *Cahier des Charges TawsilFood*, version 1.0 du 13 novembre 2026

> **Règle de travail :** le Cahier des Charges reste la seule source de vérité. Ce document transforme son périmètre en tâches d’implémentation. Les heures et pourcentages ci-dessous sont des estimations de planification, pas des exigences du Cahier. Ne pas ajouter de nouvelles fonctionnalités ou de nouvelles tables.

---

# Executive Summary

## Compréhension du projet

TawsilFood est un MVP de plateforme de livraison de repas partagé entre quatre applications qui utilisent un seul projet Supabase et une seule base PostgreSQL :

- **Web Administration** — React et Tailwind CSS, rôle `ADMIN`.
- **Web Restaurant** — React et Tailwind CSS, rôle `RESTAURANT_OWNER`.
- **Android Client** — Kotlin et Jetpack Compose, rôle `CLIENT`.
- **Android Livreur** — Kotlin et Jetpack Compose, rôle `DELIVERY`.

Supabase fournit PostgreSQL, Auth, RLS, Realtime, Storage et les fonctions serveur. Firebase Cloud Messaging assure les notifications push. MapLibre + OpenFreeMap (OpenStreetMap) fournit les cartes, le choix des adresses et le suivi de la position.

Le flux métier prioritaire est : consultation publique des restaurants et menus → inscription/connexion client → panier → création des commandes → acceptation ou refus par le restaurant → publication aux livreurs → affectation atomique à un seul livreur → récupération → livraison. Le paiement est exclusivement **à la livraison**.

Le panier peut contenir des plats de plusieurs restaurants. Une validation crée une commande distincte par restaurant, dans une transaction unique. Chaque commande conserve ses montants calculés en base : sous-total, frais de livraison, total et bénéfice de la plateforme.

## Chemin critique

1. Créer le projet Supabase et le schéma PostgreSQL exact des sept tables.
2. Initialiser le compte ADMIN, l’authentification, les quatre rôles, les statuts et les politiques RLS.
3. Implémenter les fonctions PostgreSQL qui contrôlent la création des commandes, les transitions d’état et l’affectation atomique du livreur.
4. Construire l’administration afin de gérer les restaurants, restaurateurs et livreurs nécessaires au fonctionnement.
5. Construire le Web Restaurant afin de gérer le menu et de traiter les commandes.
6. Construire Android Client pour consulter, commander et suivre.
7. Construire Android Livreur pour accepter et terminer une livraison.
8. Ajouter Realtime, Maps et FCM, puis tester le scénario inter-applications.

**Ne pas commencer les interfaces métier avant qu’un premier test Auth + RLS + cycle de commande soit réussi.** Les quatre applications dépendent des mêmes règles de données.

## Risques majeurs

| Risque du Cahier | Impact sur le planning | Mesure immédiate |
|---|---|---|
| Quatre applications pour un seul développeur (RK-01) | Très élevé | UI minimale, composants réutilisables, priorité au parcours complet plutôt qu’au polish. |
| RLS incorrecte (RK-05) | Très élevé | Activer RLS sur les sept tables et tester chaque rôle dès J2. |
| Cartes, GPS et permissions Android (RK-02, RK-08) | Élevé | Tester la permission de localisation sur un appareil réel au plus tard J6/J8 ; repli par rafraîchissement périodique. |
| Configuration FCM (RK-03) | Moyen | Préparer Firebase et les secrets avant J10 ; garder Realtime et les statuts visibles dans l’application comme repli. |
| Double affectation d’une commande (RK-04) | Élevé | Une fonction SQL atomique, jamais une affectation faite uniquement par l’interface ; test de concurrence J11. |
| Dépendances externes et réseau de démonstration (RK-06, RK-10) | Élevé | Comptes, restaurants, menus et commandes de démonstration préparés ; répétition et solution de connexion de secours. |

---

# Global Development Strategy

## Ordre d’implémentation recommandé

1. **Socle Supabase et modèle de données.** Les quatre applications consomment les mêmes sept tables ; toute modification tardive du modèle les affecterait toutes.
2. **Authentification, rôles, statuts et RLS.** L’accès doit être réellement contrôlé par la base, pas seulement masqué dans les interfaces.
3. **Fonctions métier PostgreSQL.** La création transactionnelle, les montants, les transitions et l’affectation doivent être cohérents quel que soit le client qui appelle l’opération.
4. **Administration.** Elle crée les comptes restaurateurs, rattache les restaurants et valide les livreurs : elle débloque les tests des autres applications.
5. **Web Restaurant.** Il crée le catalogue et traite les commandes ; il rend le flux de commande exploitable.
6. **Android Client.** Il rend possible la consultation publique et la création de commandes, y compris multi-restaurants.
7. **Android Livreur.** Il termine le cycle de livraison une fois que des commandes acceptées existent.
8. **Maps, GPS et notifications.** Les intégrer après validation du cycle de commande principal, sans les laisser retarder les opérations métier.
9. **Tests transverses et répétition.** Tester avec les quatre rôles et les quatre applications sur la même base.

## Dépendances entre modules

| Module | Dépend de | Débloque |
|---|---|---|
| Auth + Users + rôles | Supabase Auth, schéma | Connexion des quatre applications, RLS par rôle |
| Restaurants + Categories + MenuItems | Users, RLS, Storage | Web Restaurant, catalogue Android Client |
| Orders + OrderItems + RPC | Users, Addresses, Restaurants, MenuItems, règles métier | Commande client, traitement restaurant, liste livreur, historique admin |
| Web Administration | Auth ADMIN, tables et opérations autorisées | Création restaurateur/restaurant, validation livreur, paramètres métier |
| Web Restaurant | Auth restaurateur, restaurant lié, menu et RPC de statut | Commandes acceptées/refusées, publication aux livreurs |
| Android Client | Catalogue, Auth CLIENT, Addresses, `create_orders`, `cancel_order` | Commandes réelles et suivi client |
| Android Livreur | DELIVERY actif, commandes disponibles, `accept_delivery` | Affectation et progression de livraison |
| GPS client/livreur | Order lié, coordonnées, permissions, Maps, Realtime | Suivi de position sur la carte |
| FCM | `fcm_token`, webhook de statut, Edge Function, Firebase | Notifications push |

## Règles de réalisation pendant les 11 jours

- Garder les quatre applications dans leur périmètre technique : React/Tailwind pour le Web, Kotlin/Jetpack Compose avec MVVM pour Android.
- Garder un seul schéma PostgreSQL partagé ; versionner les changements par scripts de migration SQL.
- Faire les calculs financiers et les changements critiques dans PostgreSQL, pas dans React ou Kotlin.
- Ne jamais exposer `service_role`, les secrets Firebase ou les mots de passe initiaux dans les applications clientes. Les clients utilisent uniquement la clé publique `anon`.
- Ne pas créer de table supplémentaire : le Cahier limite le modèle à `Users`, `Addresses`, `Restaurants`, `Categories`, `MenuItems`, `Orders`, `OrderItems`.
- Ne pas implémenter le paiement en ligne. Afficher uniquement « paiement à la livraison ».
- Finir chaque journée par un commit Git et un test du livrable du jour.

---

# Day-by-Day Roadmap

> Les pourcentages sont **cumulatifs** et représentent l’avancement estimé du périmètre livrable. Les tâches sont volontairement limitées au MVP et aux éléments explicitement définis dans le Cahier.

## Day 1 — Friday, 13 November 2026

### Objectives

Créer le socle Supabase et figer le modèle de données avant de développer les écrans.

### Features to implement

- Créer le projet Supabase unique.
- Préparer les migrations SQL versionnées.
- Définir les trois enums : `user_role`, `user_status`, `order_status`.
- Créer les sept tables dans l’ordre indiqué dans la section Database Development Plan.
- Préparer l’initialisation du compte ADMIN.

### Database Tasks

- Créer `users`, lié à `auth.users(id)` ; ne jamais stocker de mot de passe dans cette table.
- Créer `addresses` et `restaurants` après `users`.
- Créer `categories` puis `menu_items`.
- Créer `orders` puis `order_items`.
- Ajouter les PK, FK, `NOT NULL`, `UNIQUE`, `CHECK`, valeurs par défaut et règles de suppression décrites dans le Cahier.
- Utiliser `uuid`, `timestamptz`, `double precision` et `numeric(10,3)` conformément au modèle.
- Vérifier les colonnes calculées et conservées : `subtotal`, `delivery_fee`, `total_price`, `platform_profit`, `commission_amount` (nom exact dans le modèle : `commission_amount`), `rejection_reason`, coordonnées du livreur et dates.

### Frontend Tasks

- Initialiser les deux projets React avec Tailwind CSS : Administration et Restaurant.
- Initialiser les deux projets Android Kotlin/Jetpack Compose : Client et Livreur.
- Configurer la connexion de chaque projet à Supabase avec la clé publique uniquement.
- Ne pas commencer les écrans métier aujourd’hui ; vérifier uniquement que les projets démarrent.

### Backend / Supabase Tasks

- Préparer le script d’initialisation de l’ADMIN : compte Auth + ligne `users` avec rôle `ADMIN` et statut `ACTIVE`.
- Préparer la configuration des environnements et des secrets côté serveur.
- Vérifier que le schéma peut être créé depuis une base vide à partir des migrations.

### Testing Tasks

- Exécuter les migrations depuis une base vide.
- Vérifier les sept tables, enums et contraintes dans Supabase.
- Vérifier les FK et les suppressions en cascade prévues.
- Vérifier que `users` ne contient aucun champ mot de passe.

### Deliverables

- Projet Supabase créé.
- Migrations initiales des sept tables et enums.
- Script d’initialisation ADMIN préparé et exécuté sur l’environnement de développement.
- Les quatre projets applicatifs démarrent.

### Estimated Completion %

**8 % cumulés**

### Risks

- Une erreur de type ou de relation dans le schéma bloquera toutes les applications.
- Le compte ADMIN ne doit pas être créé par inscription publique.

### Success Criteria

- Les sept tables et les trois enums existent et correspondent au Cahier.
- Le compte ADMIN peut être initialisé.
- Les quatre projets peuvent être lancés localement.

---

## Day 2 — Saturday, 14 November 2026

### Objectives

Sécuriser le socle et implémenter les opérations métier indispensables au cycle de commande.

### Features to implement

- Authentification Supabase commune.
- Gestion des quatre rôles et trois statuts de compte.
- RLS sur toutes les tables.
- Déclencheurs de validation de transitions et `updated_at`.
- Index prévus.
- Définition des contrats RPC ; implémenter chaque fonction métier juste avant l’application qui en dépend (Restaurant J5, Client J7, Livreur J8–J9). Cette répartition évite de tenter de coder et déboguer toutes les opérations métier dans une seule journée.

### Database Tasks

- Activer RLS sur les sept tables.
- Ajouter les politiques de lecture et d’écriture par rôle décrites dans la section Database Development Plan.
- Ajouter les contraintes de validation des transitions d’état.
- Ajouter les colonnes/données requises pour les contrôles de statut et la mise à jour automatique de `updated_at`.
- Créer les index mentionnés dans le Cahier.

### Frontend Tasks

- Créer un service d’authentification commun à chaque projet.
- Préparer les écrans de connexion de base dans les quatre applications ; les interfaces complètes seront réalisées dans les journées dédiées.
- Ajouter une vérification du rôle après connexion et une redirection vers l’espace autorisé.
- Prévoir les états `PENDING` et `SUSPENDED` dans le flux livreur.

### Backend / Supabase Tasks

- Configurer l’authentification commune et les contrôles de rôle/statut utilisés par les RPC.
- Implémenter les politiques RLS sur les sept tables.
- Ajouter le déclencheur de validation des transitions et le déclencheur `updated_at`.
- Créer les six index prévus dans la section 14.6.
- Définir et documenter les contrats des sept RPC ; leur logique complète sera implémentée au moment de l’intégration : acceptation/refus Restaurant J5, création/annulation Client J7, affectation Livreur J8, statut/localisation Livreur J9.

### Testing Tasks

- Tester les connexions ADMIN, CLIENT, RESTAURANT_OWNER et DELIVERY.
- Tester qu’un DELIVERY `PENDING` ne lit aucune commande disponible.
- Tester l’accès refusé à une table par un rôle non autorisé.
- Tester les transitions valides et invalides par le déclencheur.
- Vérifier qu’une mise à jour directe interdite sur `orders` est rejetée.
- Vérifier le plan de test et les contrats des RPC qui seront réalisés lors des journées d’intégration correspondantes.

### Deliverables

- Auth centralisée opérationnelle.
- RLS active sur les sept tables.
- Déclencheurs et index prioritaires créés et testés.
- Contrats des RPC définis ; implémentation répartie sur J5, J7, J8 et J9.

### Estimated Completion %

**20 % cumulés**

### Risks

- Les politiques RLS peuvent empêcher des écrans légitimes ou exposer des données.
- Une fonction `SECURITY DEFINER` mal protégée peut contourner les droits attendus.
- La fonction de création multi-commandes doit être réellement transactionnelle.

### Success Criteria

- Un utilisateur ne peut pas agir hors de son rôle.
- Les changements de statut non autorisés sont rejetés par PostgreSQL.
- Les contrôles de sécurité et contrats des RPC sont prêts pour l’intégration progressive.

---

## Day 3 — Sunday, 15 November 2026

### Objectives

Réaliser l’espace Administration dans le projet Web React déjà initialisé. L’espace Restaurant restera une autre zone de ce même projet et sera développé aux J4–J5.

### Features to implement

- Connexion ADMIN avec la configuration Supabase de développement.
- Tableau de bord.
- Consultation et filtrage des utilisateurs.
- Consultation des restaurants et début de leur gestion.

### Database Tasks

- Vérifier les requêtes de lecture nécessaires au dashboard : commandes par statut, utilisateurs par rôle, restaurants actifs, livreurs en attente, bénéfice total.
- Vérifier les champs `commission_rate`, `delivery_fee` et `is_active` des restaurants.
- Vérifier les requêtes de liste et de filtre sur les tables déjà créées ; ne pas ajouter de table.

### Frontend Tasks

- Utiliser uniquement le projet Supabase local/de développement, jamais la base de production ; préparer un compte `ADMIN` de test et suffisamment de données de test.
- Réutiliser l’authentification, la restauration de session et la lecture du profil déjà présentes dans le Web. Développer `A-01 Connexion` sans créer un second projet Web ni un second flux Auth.
- Ajouter les routes et le layout Admin (sidebar, header et navigation) pour le tableau de bord, les utilisateurs et les restaurants. Les contrôles de rôle protègent l’interface ; RLS demeure la protection des données. Seul un compte `ADMIN` actif accède aux opérations Admin.
- Après connexion, router selon le rôle : `ADMIN` vers `/admin`, `RESTAURANT_OWNER` vers `/restaurant`. Les comptes `CLIENT` et `DELIVERY` sont dirigés vers leurs applications Android et ne doivent pas voir l’espace Admin.
- Gérer les identifiants invalides, les sessions expirées, les profils manquants/inactifs et les accès non autorisés avec des messages compréhensibles.
- Développer `A-02 Tableau de bord` à partir des données réelles : commandes par statut, utilisateurs par rôle/statut, restaurants actifs, comptes `DELIVERY` en attente, bénéfice plateforme (`orders.platform_profit`) et commandes récentes. Prévoir chargement, états vides et erreurs ; ne pas afficher de métriques fictives.
- Développer `A-03 Utilisateurs` : liste et filtres par rôle/statut. Dans l’interface, proposer l’approbation au statut `ACTIVE` uniquement pour un compte `DELIVERY/PENDING` ; représenter un refus ou une suspension par `SUSPENDED`, puis une réactivation par `ACTIVE`. L’Edge Function n’accepte que `ACTIVE`/`SUSPENDED` et le schéma n’a pas de statut `REJECTED` distinct.
- Déployer `set-user-status` sur l’environnement Supabase de développement avant son test (la fonction existe dans le dépôt). Appeler cette Edge Function pour tout changement de statut, jamais une mise à jour directe de `users.status` depuis le navigateur :
  ```ts
  const { error } = await supabase.functions.invoke("set-user-status", {
    body: { userId, status: "SUSPENDED" },
  });
  ```
  Utiliser `"ACTIVE"` pour l’approbation/réactivation. Afficher un succès uniquement si l’invocation réussit ; signaler l’échec sans exposer les détails internes.
- Commencer `A-04 Restaurants` dans la même application Web : liste et filtres, puis formulaire de création/modification avec propriétaire lié, nom/adresse/coordonnées, commission et frais de livraison, ainsi que l’activation/désactivation. Le propriétaire lié doit exister ; terminer le parcours de création/rattachement de compte restaurateur au J4.
- Garder l’interface Restaurant (`RESTAURANT_OWNER`) distincte par rôle et par zone de navigation, mais dans ce même projet Web.

### Backend / Supabase Tasks

- Configurer et tester l’Edge Function `set-user-status` en développement ; elle vérifie qu’un `ADMIN` actif appelle l’opération et synchronise le statut du profil avec le blocage/déblocage Auth.
- Vérifier que les opérations réservées à ADMIN échouent pour un autre rôle et que les politiques RLS interdisent les accès aux données même si un utilisateur contourne l’interface.
- Calculer les indicateurs du dashboard à partir des données existantes, puis comparer les résultats aux requêtes SQL sur la base de développement.

### Testing Tasks

- Vérifier connexion, reprise de session, déconnexion, identifiants invalides et refus d’accès Admin pour les autres rôles.
- Comparer chaque total du dashboard avec les résultats SQL sur l’environnement de développement.
- Tester les filtres et l’approbation `DELIVERY/PENDING` avec des comptes dédiés ; vérifier qu’une suspension bloque la connexion et les accès protégés, puis que la réactivation les rétablit. Ne pas suspendre le seul compte Admin de test.
- Vérifier les erreurs d’autorisation et d’opération sans divulguer de détails internes.
- Tester les filtres et les contrôles d’activation/désactivation des restaurants ; tester les validations du formulaire lorsqu’il est commencé.

### Deliverables

- Espace Admin utilisable dans le projet Web existant, avec accès réservé aux comptes `ADMIN` actifs.
- Connexion réutilisant Supabase Auth et routage des deux rôles Web vers leur zone respective.
- Dashboard avec indicateurs vérifiés sur la base de développement.
- Liste utilisateurs filtrable et changements de statut passés par l’Edge Function de développement.
- Liste des restaurants, filtres et début du formulaire/contrôles de gestion dans le même projet Web.

### Estimated Completion %

**29 % cumulés**

### Risks

- Perdre trop de temps sur la présentation du dashboard.
- Les chiffres agrégés peuvent être erronés si les filtres ou statuts sont mal interprétés.

### Success Criteria

- L’ADMIN actif se connecte et accède à son espace dans l’application Web ; les autres rôles ne peuvent accéder ni aux routes ni aux données Admin.
- Les indicateurs correspondent aux données PostgreSQL.
- Les changements de statut réussis passent par `set-user-status` en développement, et une suspension/réactivation est vérifiée sur des comptes de test.

---

## Day 4 — Monday, 16 November 2026

### Objectives

Terminer les opérations d’administration nécessaires au démarrage des restaurants et livreurs, puis commencer l’espace Restaurant dans le même projet Web.

### Features to implement

- Gestion des restaurants et paramètres financiers.
- Création du compte restaurateur et rattachement au restaurant.
- Validation/refus/suspension des livreurs.
- Consultation globale des commandes.
- Connexion `RESTAURANT_OWNER` à l’espace Restaurant du projet Web existant.

### Database Tasks

- Vérifier la relation `restaurants.owner_id` vers `users.id`.
- Vérifier les politiques ADMIN de modification du statut utilisateur et des paramètres restaurant.
- Vérifier que les changements de commission/frais ne modifient pas les commandes déjà créées.

### Frontend Tasks

- Terminer `A-04 Restaurants`.
- Développer `A-05 Comptes restaurateurs` : formulaire d’identité, e-mail, mot de passe initial et rattachement restaurant.
- Développer `A-06 Comptes livreurs` : listes par statut et actions valider/refuser/suspendre.
- Développer `A-07 Commandes` : tableau global, filtres statut/restaurant/date et détail des montants.
- Initialiser le layout de l’espace Restaurant et `R-01 Connexion` dans le projet Web existant ; ne pas créer un deuxième projet React.

### Backend / Supabase Tasks

- Développer l’Edge Function sécurisée de création du compte restaurateur : création Auth, ligne `users` `RESTAURANT_OWNER` et restaurant rattaché selon le flux du Cahier. Garder la clé `service_role` uniquement dans les secrets serveur.
- Connecter les actions ADMIN de validation/suspension des livreurs.
- Vérifier la mise à jour des paramètres `commission_rate` et `delivery_fee`.
- Vérifier la lecture administrative des commandes, utilisateurs et restaurants.

### Testing Tasks

- Créer un compte restaurateur depuis l’interface Admin et vérifier sa connexion.
- Vérifier le rattachement de son compte au bon restaurant.
- Inscrire un livreur et vérifier qu’il apparaît `PENDING`.
- Valider ce livreur puis vérifier que son statut devient `ACTIVE`.
- Modifier le taux/frais et confirmer qu’une ancienne commande conserve ses valeurs.
- Vérifier les filtres de commandes.

### Deliverables

- Application Administration utilisable pour les fonctions prévues.
- Edge Function de création restaurateur.
- Compte restaurateur et livreur de test prêts.
- Espace Restaurant du projet Web existant démarré.

### Estimated Completion %

**38 % cumulés**

### Risks

- La création Auth depuis le navigateur exposerait un secret : elle doit passer par la fonction serveur.
- Le temps consacré à l’Admin ne doit pas déborder sur les journées Client/Livreur.

### Success Criteria

- L’ADMIN peut créer un restaurateur utilisable et rattacher le compte à un restaurant.
- L’ADMIN peut valider un livreur `PENDING`.
- L’ADMIN peut consulter toutes les commandes et configurer les montants des nouvelles commandes.

---

## Day 5 — Tuesday, 17 November 2026

### Objectives

Terminer l’espace Restaurant du projet Web existant : gestion du restaurant, menu, images et traitement des commandes.

### Features to implement

- Connexion réservée à `RESTAURANT_OWNER`.
- Informations et localisation du restaurant.
- Catégories et plats.
- Téléversement du logo, de la couverture et des images des plats.
- Commandes en temps réel, acceptation et refus avec motif.

### Database Tasks

- Vérifier l’isolation du propriétaire : il ne lit/modifie que son restaurant, ses catégories, ses plats et ses commandes.
- Vérifier que les plats associés à des commandes ne sont pas supprimés ; ils sont rendus indisponibles.
- Vérifier que les nouvelles commandes utilisent uniquement des restaurants actifs et des plats disponibles.

### Frontend Tasks

- Terminer le layout de l’espace Restaurant : sidebar Commandes, Mon restaurant, Catégories, Plats ; header avec nom du restaurant et déconnexion. Cet espace reste distinct de l’Admin, mais appartient au même projet React.
- Développer `R-02 Commandes` : liste, filtres par statut, alerte visuelle à l’arrivée d’une commande.
- Développer `R-03 Détail d’une commande` : client, lignes, quantités, montants, accepter/refuser et motif obligatoire.
- Développer `R-04 Mon restaurant` : nom, description, adresse, logo, couverture et sélection de position sur la carte.
- Développer `R-05 Catégories` : CRUD.
- Développer `R-06 Plats` : CRUD, catégorie, prix, image, disponibilité et suppression selon la règle métier.

### Backend / Supabase Tasks

- Implémenter `restaurant_accept_order(order_id)` : restaurateur du restaurant concerné uniquement ; `CREATED` puis `ACCEPTED`, puis `AVAILABLE_FOR_DELIVERY` selon la transition décrite.
- Implémenter `restaurant_reject_order(order_id, reason)` : restaurateur concerné uniquement ; motif obligatoire ; statut final `REJECTED`.
- Connecter les actions du Web Restaurant à ces deux fonctions SQL.
- Activer l’abonnement Supabase Realtime sur les nouvelles commandes du restaurant.
- Configurer le Storage pour logo, couverture et images de plats ; formats JPEG/PNG, maximum 2 Mo, écriture limitée au propriétaire de son restaurant.
- Enregistrer uniquement les URL d’images dans les colonnes prévues.

### Testing Tasks

- Vérifier qu’un restaurateur ne voit aucune donnée d’un autre restaurant.
- Créer/modifier/supprimer une catégorie.
- Créer/modifier/rendre indisponible un plat ; vérifier son affichage côté catalogue.
- Téléverser une image conforme et rejeter un fichier trop volumineux ou d’un type non accepté.
- Envoyer une commande test et vérifier la réception Realtime.
- Accepter une commande et vérifier `AVAILABLE_FOR_DELIVERY`.
- Refuser une commande sans motif puis avec motif ; seule la seconde action doit réussir.

### Deliverables

- Espace Restaurant fonctionnel dans l’application Web unique.
- Catalogue modifiable et visible dans la base.
- Images hébergées dans Supabase Storage.
- Commandes reçues et traitées.

### Estimated Completion %

**48 % cumulés**

### Risks

- Les politiques Storage et RLS doivent empêcher l’écriture dans l’espace d’un autre restaurant.
- La logique d’acceptation doit publier la commande aux livreurs automatiquement.

### Success Criteria

- Le restaurateur gère uniquement ses données.
- Une commande apparaît en temps réel.
- Elle peut être acceptée ou refusée avec motif obligatoire.

---

## Day 6 — Wednesday, 18 November 2026

### Objectives

Construire la consultation publique et l’authentification de l’application Android Client.

### Features to implement

- Navigation Client.
- Consultation et recherche des restaurants sans connexion.
- Détail restaurant, catégories et plats.
- Fiche plat et ajout au panier local.
- Inscription, connexion et gestion de session.

### Database Tasks

- Vérifier que les visiteurs non authentifiés lisent uniquement les restaurants actifs et leurs catégories/plats.
- Vérifier que les informations personnelles restent protégées.
- Préparer les lectures de menu utilisées par l’application Android.

### Frontend Tasks

- Mettre en place navigation Compose et structure MVVM (UI, ViewModel, couche données).
- Développer `C-01 Écran de démarrage` avec vérification de session.
- Développer `C-02 Accueil – restaurants` avec recherche et liste des restaurants actifs.
- Développer `C-03 Détail d’un restaurant` avec logo, couverture, adresse, catégories et plats.
- Développer `C-04 Fiche plat` sous forme de feuille modale avec quantité et ajout.
- Développer `C-06 Connexion` et `C-07 Inscription`.
- Conserver le panier sur l’appareil ; ne pas imposer l’authentification pour consulter le catalogue.

### Backend / Supabase Tasks

- Connecter le catalogue aux lectures publiques autorisées par RLS.
- Connecter inscription/connexion à Supabase Auth.
- À l’inscription client, créer une ligne `users` de rôle `CLIENT` et statut `ACTIVE` selon le flux retenu.
- Vérifier le chargement des images du Storage dans le catalogue.

### Testing Tasks

- Ouvrir l’application sans connexion et consulter les restaurants, la recherche, un restaurant et son menu.
- Vérifier qu’un restaurant inactif n’est pas visible publiquement.
- Ajouter un plat au panier sans connexion.
- S’inscrire et se connecter avec un compte CLIENT.
- Tester les erreurs d’e-mail déjà utilisé et de champs invalides.

### Deliverables

- Parcours public de consultation Client.
- Inscription et connexion Client.
- Panier local capable de contenir des articles de restaurants différents.

### Estimated Completion %

**59 % cumulés**

### Risks

- Une mauvaise navigation ou une gestion de session fragile peut retarder checkout et historique.
- Ne pas reconstruire le catalogue avec des données fictives : il doit lire les mêmes tables que le Web Restaurant.

### Success Criteria

- Un visiteur consulte les restaurants et menus sans connexion.
- L’authentification est exigée uniquement pour les opérations protégées, notamment commander.
- Le panier local conserve les plats de plusieurs restaurants.

---

## Day 7 — Thursday, 19 November 2026

### Objectives

Terminer le parcours de commande Client, y compris multi-restaurants, adresse, annulation et historique.

### Features to implement

- Profil et adresses.
- Choix d’adresse sur carte.
- Panier regroupé par restaurant.
- Récapitulatif et commande Cash On Delivery.
- Création de commandes multi-restaurants atomique.
- Historique et annulation tant que `CREATED`.

### Database Tasks

- Vérifier la relation entre `addresses`, `orders` et `users`.
- Vérifier que la commande conserve l’adresse sélectionnée et les coordonnées nécessaires.
- Tester les calculs pour chaque restaurant : sous-total, frais de livraison, total, bénéfice et montant revenant au restaurant.
- Vérifier le gel des prix unitaires et des commissions dans `order_items`.

### Frontend Tasks

- Développer `C-05 Panier` : regroupement par restaurant, modification quantité, suppression, sous-total/frais/total par restaurant.
- Développer `C-08 Choix de l’adresse sur la carte` : repère déplaçable, géocodage inverse, libellé et coordonnées.
- Développer `C-09 Récapitulatif de commande` : adresse, détail par restaurant, total et mention « à la livraison ».
- Développer `C-10 Mes commandes`.
- Développer `C-11 Suivi d’une commande` pour le statut, détails et motif de refus ; afficher Annuler uniquement si `CREATED`.
- Développer `C-12 Profil` et `C-13 Mes adresses`.
- Conserver le panier après redirection vers connexion ; le vider uniquement après confirmation réussie.

### Backend / Supabase Tasks

- Implémenter `create_orders(address_id, lines)` : une commande par restaurant dans une transaction unique ; vérifier restaurant actif et plats disponibles ; figer les prix unitaires ; calculer sous-total, frais, total et commissions en base.
- Connecter le checkout à `create_orders` en un seul appel.
- Envoyer l’adresse et les lignes regroupées par restaurant à la fonction ; ne pas calculer les montants dans Android.
- Implémenter `cancel_order(order_id)` et connecter l’annulation : uniquement client propriétaire, uniquement statut `CREATED`.
- Vérifier l’accès client uniquement à ses commandes et adresses.

### Testing Tasks

- Tester un panier contenant des plats provenant de deux restaurants.
- Vérifier la création de deux commandes `CREATED` dans une seule transaction.
- Comparer les montants avec le calcul de référence du Cahier (10 % de commission, frais de livraison configurés par restaurant).
- Rendre un plat indisponible avant validation : la transaction doit être refusée, sans commande partielle.
- Annuler une commande `CREATED` ; vérifier que l’annulation après acceptation est refusée.
- Vérifier historique, profil et gestion des adresses.

### Deliverables

- Parcours Client complet de consultation à commande.
- Panier multi-restaurants et création transactionnelle.
- Historique, détail, annulation et profil/adresses.

### Estimated Completion %

**70 % cumulés**

### Risks

- Ne pas décomposer l’appel de création en plusieurs insertions faites depuis Android : l’atomicité serait perdue.
- Les montants doivent provenir de PostgreSQL, et non d’une valeur envoyée par le client.
- La carte et le géocodage peuvent consommer du temps ; préserver le choix du repère et les coordonnées requises.

### Success Criteria

- Le scénario à deux restaurants crée toutes les commandes ou aucune.
- Les montants sont exacts et figés.
- Seule une commande `CREATED` peut être annulée par son client.

---

## Day 8 — Friday, 20 November 2026

### Objectives

Construire l’application Android Livreur jusqu’à l’acceptation atomique d’une commande.

### Features to implement

- Inscription livreur et statut `PENDING`.
- Connexion.
- Écran d’attente/suspension.
- Liste des commandes disponibles.
- Détail et acceptation d’une commande.
- Liste des livraisons.

### Database Tasks

- Vérifier que le statut du livreur est consulté à chaque opération sensible.
- Vérifier que les commandes visibles sont `AVAILABLE_FOR_DELIVERY`.
- Vérifier que l’affectation enregistre l’identifiant du livreur dans `orders.delivery_id` et ne permet qu’un seul livreur.

### Frontend Tasks

- Mettre en place navigation Compose et MVVM pour Livreur.
- Développer `L-01 Écran de démarrage` avec redirection selon session/statut.
- Développer `L-02 Connexion` et `L-03 Inscription livreur`.
- Développer `L-04 Compte en attente / suspendu` ; aucun écran de commande ne doit être accessible à ces statuts.
- Développer `L-05 Commandes disponibles`.
- Développer `L-06 Détail d’une commande disponible` avec restaurant, adresse, plats, total à encaisser, carte et bouton Accepter.
- Développer `L-07 Mes livraisons`.

### Backend / Supabase Tasks

- Inscrire un compte `DELIVERY` en statut `PENDING`.
- Implémenter `accept_delivery(order_id)` : vérifier le compte DELIVERY `ACTIVE` ; affecter uniquement si le statut est `AVAILABLE_FOR_DELIVERY` et `delivery_id` est NULL ; gérer l’erreur `ORDER_ALREADY_TAKEN`.
- Connecter l’acceptation au RPC `accept_delivery`.
- Actualiser la liste des commandes disponibles via Supabase Realtime.
- Retourner et afficher un message explicite si la commande a déjà été prise.

### Testing Tasks

- Créer un nouveau livreur et vérifier `PENDING`.
- Vérifier qu’il ne voit aucune commande avant validation.
- Valider le livreur depuis Admin et vérifier que la liste devient accessible.
- Tester l’acceptation d’une commande.
- Simuler deux tentatives d’acceptation concurrentes et vérifier qu’une seule réussit.

### Deliverables

- Inscription et connexion Livreur.
- Écrans d’attente et suspension.
- Liste et détail des commandes disponibles.
- Affectation atomique opérationnelle.

### Estimated Completion %

**79 % cumulés**

### Risks

- Ne pas faire une simple lecture puis une mise à jour depuis l’application : deux livreurs pourraient gagner la course.
- Les livreurs non validés ne doivent pas obtenir les données des commandes, même par appel direct.

### Success Criteria

- Un compte `PENDING` ne voit aucune commande.
- Un compte `ACTIVE` peut prendre une commande.
- Une commande ne peut être affectée qu’à un seul livreur.

---

## Day 9 — Saturday, 21 November 2026

### Objectives

Terminer le cycle Livreur et connecter le suivi de position côté Client.

### Features to implement

- Détail de la livraison assignée.
- Transition `ASSIGNED` → `PICKED_UP` → `DELIVERED`.
- Partage GPS avec consentement pendant la livraison.
- Carte Livreur et suivi côté Client via Realtime.
- Arrêt du partage à la fin de la livraison.

### Database Tasks

- Vérifier la mise à jour des trois champs de position dans `orders` : `driver_latitude`, `driver_longitude`, `driver_location_updated_at`.
- Vérifier que seul le livreur assigné peut modifier le statut et la position.
- Vérifier que le partage est possible pendant `ASSIGNED` et `PICKED_UP` uniquement.

### Frontend Tasks

- Terminer `L-08 Livraison en cours` : carte, restaurant, adresse client, informations client autorisées, boutons « Commande récupérée » et « Commande livrée ».
- Terminer `L-09 Profil`.
- Demander l’autorisation de localisation avec consentement explicite.
- Envoyer périodiquement la position uniquement pendant une livraison active.
- Compléter `C-11 Suivi d’une commande` : carte avec restaurant, adresse et position du livreur ; abonnement Realtime aux changements de commande.
- Afficher un état compréhensible si la permission de localisation n’est pas accordée.

### Backend / Supabase Tasks

- Implémenter `update_delivery_status(order_id, status)` : seul le livreur assigné peut passer à `PICKED_UP`, puis à `DELIVERED`.
- Implémenter `update_driver_location(order_id, lat, lng)` : seul le livreur assigné peut actualiser la position pendant `ASSIGNED` ou `PICKED_UP`.
- Connecter les boutons de statut à `update_delivery_status`.
- Connecter les mises à jour GPS à `update_driver_location`.
- Configurer les abonnements Realtime côté Client et les lectures de localisation selon les droits prévus.
- S’assurer que la position est accessible uniquement au client concerné, au livreur et à l’ADMIN.

### Testing Tasks

- Vérifier la transition `ASSIGNED` → `PICKED_UP` → `DELIVERED`.
- Tenter une transition non autorisée et vérifier son rejet.
- Vérifier que le livreur non assigné ne peut ni mettre à jour le statut ni envoyer une position.
- Vérifier que la position apparaît côté Client après plusieurs mises à jour.
- Vérifier que le partage de position s’arrête après `DELIVERED`.
- Tester le parcours avec permission refusée et avec perte de connexion.

### Deliverables

- Cycle de livraison complet.
- Partage de position GPS limité à la livraison active.
- Suivi de position sur la carte côté Client.

### Estimated Completion %

**87 % cumulés**

### Risks

- Les permissions, restrictions de localisation en arrière-plan et la clé Maps peuvent retarder le suivi.
- En cas de difficulté, utiliser le repli explicitement prévu par le Cahier : position rafraîchie périodiquement et mises à jour de statut visibles dans l’application.

### Success Criteria

- Le livreur assigné termine la livraison sans transition invalide.
- Le Client voit la position mise à jour pendant la livraison.
- Le partage de position s’arrête à la livraison terminée.

---

## Day 10 — Sunday, 22 November 2026

### Objectives

Activer les notifications push et stabiliser l’intégration des quatre applications.

### Features to implement

- Enregistrement du jeton FCM dans `users.fcm_token`.
- Notifications push déclenchées par les changements de statut.
- Notification des livreurs actifs lors de la publication d’une commande.
- Realtime pour les commandes du restaurant et les commandes disponibles des livreurs.
- Vérification croisée des quatre applications.

### Database Tasks

- Vérifier que le jeton FCM est associé à l’utilisateur connecté.
- Vérifier que les changements de statut sont enregistrés et déclenchent le webhook configuré.
- Vérifier que les filtres de destinataires correspondent aux rôles/statuts prévus.

### Frontend Tasks

- Configurer la réception des notifications dans les deux applications Android.
- Demander la permission de notification selon le comportement Android.
- Vérifier l’affichage d’une notification pour le client à chaque événement prévu.
- Vérifier la réception des nouvelles commandes par les livreurs actifs.
- Vérifier l’alerte visuelle Realtime du Web Restaurant.
- Corriger les erreurs visibles de navigation, chargement et messages d’erreur dans les quatre applications.

### Backend / Supabase Tasks

- Configurer le projet Firebase et les secrets serveur requis.
- Créer l’Edge Function d’envoi FCM appelée par le webhook de changement de statut.
- Couvrir les événements définis dans le Cahier : commande créée, acceptée, refusée avec motif, disponible aux livreurs, assignée, récupérée et livrée.
- À la publication `AVAILABLE_FOR_DELIVERY`, notifier les livreurs `ACTIVE`.
- Maintenir les clés serveur Firebase et Supabase dans les secrets serveur uniquement.

### Testing Tasks

- Tester chaque événement de notification avec un compte/appareil destinataire.
- Vérifier qu’un livreur `PENDING` ou `SUSPENDED` ne reçoit pas de notification de commande disponible.
- Vérifier que le restaurant reçoit la nouvelle commande via Realtime.
- Vérifier que Client et Livreur voient les mises à jour Realtime même si une notification push n’est pas affichée.
- Tester l’intégration complète d’une commande acceptée et d’une commande refusée.

### Deliverables

- FCM configuré et Edge Function de notification.
- Jetons d’appareil enregistrés.
- Realtime et push vérifiés dans le flux principal.
- Quatre applications connectées au même projet Supabase.

### Estimated Completion %

**94 % cumulés**

### Risks

- FCM peut échouer en raison de la configuration Firebase ou des autorisations Android.
- Ne pas bloquer le flux métier sur le push : le repli du Cahier est la mise à jour des statuts dans l’application via Realtime.

### Success Criteria

- Les événements attendus déclenchent les notifications correspondantes lorsque FCM est configuré.
- Le flux reste compréhensible dans les applications grâce à Realtime si le push est indisponible.
- Les secrets ne sont présents dans aucun code client.

---

## Day 11 — Monday, 23 November 2026

### Objectives

Geler les fonctionnalités, tester les critères d’acceptation, corriger les anomalies bloquantes et préparer les données de démonstration.

### Features to implement

- Aucun nouveau périmètre.
- Corrections uniquement sur les fonctionnalités déjà prévues.
- Vérification complète des rôles, montants, commandes, GPS, Realtime et FCM.
- Préparation du jeu de données de démonstration.

### Database Tasks

- Rejouer les migrations sur une base propre ou un environnement de test contrôlé.
- Vérifier RLS sur les sept tables pour les quatre rôles et le visiteur.
- Vérifier les contraintes FK, CHECK, NOT NULL et enums.
- Vérifier les index prévus.
- Vérifier les calculs et les snapshots financiers.
- Vérifier toutes les transitions et les statuts finaux `DELIVERED`, `REJECTED`, `CANCELLED`.
- Vérifier le test de concurrence `accept_delivery`.

### Frontend Tasks

- Faire un passage sur les 35 écrans répertoriés dans le Screen Development Plan.
- Corriger les écrans qui ne se chargent pas, actions sans résultat, formulaires bloquants et mauvais états vides.
- Vérifier la navigation et la déconnexion des quatre rôles.
- Vérifier les états d’erreur réseau, permission refusée, compte en attente et compte suspendu.
- Vérifier que les informations des restaurants/plats créées dans le Web sont visibles côté Client.

### Backend / Supabase Tasks

- Contrôler que les opérations `orders` passent uniquement par les fonctions prévues.
- Revoir la protection des fonctions privilégiées et des secrets.
- Vérifier les politiques Storage et les limites d’images.
- Vérifier le webhook et les destinataires FCM.
- Ne pas ajouter de nouvelles tables, services ou endpoints hors Cahier.

### Testing Tasks

- Exécuter les tests de la section Testing Strategy et cocher les critères CA-01 à CA-19.
- Tester le scénario multi-restaurants avec un restaurant qui accepte et un qui refuse.
- Tester un livreur en attente puis validé.
- Tester les tentatives d’affectation concurrentes.
- Tester la progression jusqu’à `DELIVERED` et le suivi côté Client.
- Vérifier les notifications et le repli Realtime.
- Faire au moins une répétition intégrale sans intervention manuelle dans la base pendant le scénario.

### Deliverables

- Plateforme intégrée testée.
- Jeu de données de démonstration prêt.
- Liste d’anomalies bloquantes résolues ou repli documenté.
- Checklist CA-01 à CA-19 renseignée.

### Estimated Completion %

**100 % du périmètre de développement ciblé**

### Risks

- Une dernière modification de schéma peut casser plusieurs applications ; éviter toute refonte.
- Les comptes de démonstration, la connexion Internet et les permissions Android peuvent faire échouer une répétition.

### Success Criteria

- Le scénario principal est exécuté intégralement sans erreur bloquante.
- Les tests de sécurité et de double affectation réussissent.
- Les éléments manquants sont limités aux simplifications de repli autorisées par le Cahier.

---

## Day 12 — Tuesday, 24 November 2026 — Closure (not an additional development day)

Le Cahier réserve cette journée à la finalisation et à la livraison. Ne pas y planifier de nouvelle fonctionnalité.

- Finaliser la documentation et les diagrammes UML D1–D7 déjà prévus dans le Cahier.
- Vérifier que le dépôt contient le code source, les migrations SQL, le Cahier des Charges et les codes PlantUML.
- Générer les livrables des deux applications Web et les APK Android nécessaires à la démonstration.
- Refaire une répétition complète du scénario jury.
- Préparer une connexion de secours, les comptes de démonstration et les données prêtes.
- Livrer le projet et le dossier.

**Critère de clôture :** le dépôt et les livrables sont accessibles, les quatre applications démarrent et le scénario de démonstration est répétable.

---

# Implementation Order

Les heures sont des estimations pratiques. Les dépendances indiquent ce qui doit être terminé avant de commencer réellement la fonctionnalité.

| # | Feature | Priority | Estimated Hours | Dependencies |
|---:|---|---|---:|---|
| 1 | Création du projet Supabase et environnements | P1 | 1.5 h | Aucune |
| 2 | Migrations, enums et sept tables | P1 | 4 h | 1 |
| 3 | Initialisation du compte ADMIN | P1 | 1 h | 2, Supabase Auth |
| 4 | Authentification centralisée et profils | P1 | 2.5 h | 2–3 |
| 5 | Gestion des rôles et statuts de compte | P1 | 1.5 h | 4 |
| 6 | RLS sur les sept tables | P1 | 4 h | 2, 5 |
| 7 | Déclencheur de validation des transitions | P1 | 1.5 h | 2, enums |
| 8 | Déclencheur `updated_at` | P1 | 0.5 h | 2 |
| 9 | RPC `create_orders` transactionnelle | P1 | 3 h | 2, 6, 7 |
| 10 | RPC `restaurant_accept_order` | P1 | 1 h | 6–7, Orders |
| 11 | RPC `restaurant_reject_order` | P1 | 1 h | 6–7, Orders |
| 12 | RPC `accept_delivery` atomique | P1 | 1.5 h | 5–7, Orders |
| 13 | RPC `update_delivery_status` | P1 | 1 h | 7, 12 |
| 14 | RPC `cancel_order` | P2 | 0.75 h | 7, 9 |
| 15 | RPC `update_driver_location` | P3 | 0.75 h | 12, Orders |
| 16 | Index de la section 14.6 | P1 | 0.75 h | 2 |
| 17 | Storage images + politiques d’accès | P1 | 1.5 h | 5, Restaurants |
| 18 | Edge Function création restaurateur | P2 | 2 h | 3–5, 6 |
| 19 | Edge Function FCM + webhook statut | P3 | 2.5 h | 4, FCM token, changements de statut |
| 20 | Web Administration : connexion et layout | P1 | 1.5 h | 4–6 |
| 21 | Web Administration : dashboard | P2 | 1.5 h | 20, données commandes/utilisateurs |
| 22 | Web Administration : utilisateurs et statuts | P2 | 1.5 h | 20, 6 |
| 23 | Web Administration : restaurants et paramètres | P2 | 2 h | 20, 6 |
| 24 | Web Administration : comptes restaurateurs | P2 | 1.5 h | 18, 20 |
| 25 | Web Administration : validation livreurs | P1 | 1 h | 20, 5 |
| 26 | Web Administration : toutes les commandes | P2 | 1.5 h | 20, RLS Orders |
| 27 | Web Restaurant : connexion et layout | P1 | 1 h | 4–6 |
| 28 | Web Restaurant : informations et position | P2 | 2 h | 17, Maps, restaurant lié |
| 29 | Web Restaurant : catégories et plats | P1 | 3 h | 17, RLS |
| 30 | Web Restaurant : commandes et détails | P1 | 2 h | 10–11, Realtime |
| 31 | Web Restaurant : acceptation/refus | P1 | 1 h | 10–11, 30 |
| 32 | Android Client : navigation et catalogue public | P1 | 3.5 h | 2, 6, Restaurants/MenuItems |
| 33 | Android Client : inscription/connexion/profil | P1 | 2.5 h | 4–5 |
| 34 | Android Client : panier multi-restaurants | P2 | 2 h | 32 |
| 35 | Android Client : adresses et carte | P2 | 2.5 h | 6, Maps |
| 36 | Android Client : commande et calculs via RPC | P1/P2 | 2.5 h | 9, 34–35 |
| 37 | Android Client : historique et annulation | P2 | 1.5 h | 14, 36 |
| 38 | Android Client : suivi commande et carte | P3 | 2 h | Realtime, 15, Maps |
| 39 | Android Livreur : inscription/connexion/attente | P1 | 2 h | 4–6 |
| 40 | Android Livreur : liste et détail des commandes | P1 | 2 h | 6, 10, 12 |
| 41 | Android Livreur : acceptation atomique | P1 | 1 h | 12 |
| 42 | Android Livreur : mes livraisons et statuts | P1 | 1.5 h | 13, 41 |
| 43 | Android Livreur : carte et GPS | P3 | 2.5 h | 15, Maps, permissions |
| 44 | FCM token et notifications Client/Livreur | P3 | 2.5 h | 19, applications Android |
| 45 | Intégration quatre applications + tests sécurité/concurrence | P1 | 5 h | 20–44 |

**Priorités :** P1 = priorité 1 du Cahier ; P2 = priorité 2 ; P3 = priorité 3. Quand une fonctionnalité est marquée P1/P2, son socle de fonctionnement est P1 et son parcours complet relève de P2.

---

# Screen Development Plan

Les 35 écrans ci-dessous reprennent les références de la section 15 du Cahier. Les heures sont des estimations pour une interface MVP fonctionnelle, sans travail de design non exigé.

| Screen | Application | Priority | Estimated Hours | Depends On |
|---|---|---:|---:|---|
| C-01 Écran de démarrage | Android Client | P1 | 0.5 h | Auth, navigation |
| C-02 Accueil – restaurants | Android Client | P1 | 2 h | Restaurants actifs, RLS public |
| C-03 Détail d’un restaurant | Android Client | P1 | 2 h | Restaurants, Categories, MenuItems, Storage |
| C-04 Fiche plat | Android Client | P1 | 1 h | MenuItems, panier local |
| C-05 Panier | Android Client | P2 | 2.5 h | C-04, prix/frais par restaurant |
| C-06 Connexion | Android Client | P1 | 1 h | Supabase Auth, Users |
| C-07 Inscription | Android Client | P1 | 1.5 h | Supabase Auth, création CLIENT |
| C-08 Choix de l’adresse sur la carte | Android Client | P2 | 2.5 h | Addresses, MapLibre/OpenFreeMap, géocodage inverse |
| C-09 Récapitulatif de commande | Android Client | P2 | 1.5 h | Panier, adresse, `create_orders` |
| C-10 Mes commandes | Android Client | P2 | 1.5 h | Orders, RLS client |
| C-11 Suivi d’une commande | Android Client | P3 | 3 h | Orders, Realtime, Maps, localisation |
| C-12 Profil | Android Client | P2 | 1 h | Users, Auth |
| C-13 Mes adresses | Android Client | P2 | 1.5 h | Addresses, C-08 |
| L-01 Écran de démarrage | Android Livreur | P1 | 0.5 h | Auth, statut utilisateur |
| L-02 Connexion | Android Livreur | P1 | 1 h | Supabase Auth, Users |
| L-03 Inscription livreur | Android Livreur | P1 | 1.5 h | Supabase Auth, création DELIVERY/PENDING |
| L-04 Compte en attente / suspendu | Android Livreur | P1 | 0.5 h | `user_status`, RLS |
| L-05 Commandes disponibles | Android Livreur | P1 | 2 h | Orders, rôle DELIVERY ACTIVE, Realtime |
| L-06 Détail d’une commande disponible | Android Livreur | P1 | 1.5 h | Orders, Restaurants, Addresses, OrderItems |
| L-07 Mes livraisons | Android Livreur | P1 | 1.5 h | Orders assignées au livreur |
| L-08 Livraison en cours | Android Livreur | P3 | 3 h | Maps, GPS, RPC statuts/localisation |
| L-09 Profil | Android Livreur | P2 | 1 h | Users, Auth |
| R-01 Connexion | Web Restaurant | P1 | 1 h | Auth, rôle RESTAURANT_OWNER |
| R-02 Commandes | Web Restaurant | P1 | 2 h | Orders, Realtime, restaurant lié |
| R-03 Détail d’une commande | Web Restaurant | P1 | 1.5 h | Orders, OrderItems, RPC accept/reject |
| R-04 Mon restaurant | Web Restaurant | P2 | 2.5 h | Restaurants, Storage, MapLibre/OpenFreeMap |
| R-05 Catégories | Web Restaurant | P1 | 1.5 h | Categories, RLS |
| R-06 Plats | Web Restaurant | P1 | 2.5 h | MenuItems, Storage, Categories |
| A-01 Connexion | Web Administration | P1 | 1 h | Auth, rôle ADMIN |
| A-02 Tableau de bord | Web Administration | P2 | 2 h | Agrégations Orders/Users/Restaurants |
| A-03 Utilisateurs | Web Administration | P2 | 2 h | Users, filtres, statuts |
| A-04 Restaurants | Web Administration | P2 | 2 h | Restaurants, paramètres et activation |
| A-05 Comptes restaurateurs | Web Administration | P2 | 1.5 h | Edge Function création restaurateur |
| A-06 Comptes livreurs | Web Administration | P1 | 1.5 h | Users DELIVERY, statuts |
| A-07 Commandes | Web Administration | P2 | 2 h | Orders, filtres, détail |

---

# Database Development Plan

## Table creation order

Créer les enums avant les tables, puis respecter les dépendances ci-dessous. Les noms présentés en minuscules sont ceux à utiliser dans l’implémentation conformément aux conventions de la section 14.1.

| Creation Order | Table | Purpose | Priority | Dependencies |
|---:|---|---|---|---|
| 1 | `users` | Profil applicatif lié à `auth.users`, identité, e-mail, téléphone, rôle, statut et `fcm_token`. | P1 | Supabase Auth, `user_role`, `user_status` |
| 2 | `addresses` | Adresses de livraison d’un utilisateur avec latitude/longitude. | P1 | `users` |
| 3 | `restaurants` | Informations restaurant, propriétaire, coordonnées, images, commission, frais et activation. | P1 | `users` |
| 4 | `categories` | Catégories du menu d’un restaurant. | P1 | `restaurants` |
| 5 | `menu_items` | Plats d’une catégorie, prix, image et disponibilité. | P1 | `categories` |
| 6 | `orders` | Commande d’un client auprès d’un restaurant, adresse, statut, livreur, montants, motif et position GPS. | P1 | `users`, `restaurants`, `addresses`, `order_status` |
| 7 | `order_items` | Lignes de commande, quantité, prix unitaire figé et commission de ligne. | P1 | `orders`, `menu_items` |

### Éléments de schéma à ne pas oublier

- Enums : `user_role` = `ADMIN`, `RESTAURANT_OWNER`, `CLIENT`, `DELIVERY` ; `user_status` = `PENDING`, `ACTIVE`, `SUSPENDED` ; `order_status` = `CREATED`, `ACCEPTED`, `AVAILABLE_FOR_DELIVERY`, `ASSIGNED`, `PICKED_UP`, `DELIVERED`, `REJECTED`, `CANCELLED`.
- `users.id` référence `auth.users(id)` ; aucun mot de passe dans `users`.
- `addresses.latitude` et `addresses.longitude` sont obligatoires.
- `restaurants.latitude` et `restaurants.longitude` sont obligatoires ; `commission_rate` est compris entre 0 et 1 ; `delivery_fee` est positif ou nul.
- `menu_items.prix` est positif ou nul ; `is_available` vaut `true` par défaut.
- `order_items.quantite` est strictement positive ; `prix_unitaire` et la commission de ligne sont conservés.
- `orders` conserve le sous-total, les frais, le total, le bénéfice, le motif de refus, la position du livreur et `updated_at`.
- Les montants sont en DT avec trois décimales (`numeric(10,3)`).
- Un plat déjà commandé ne doit pas être supprimé : le rendre indisponible.
- Les statuts `DELIVERED`, `REJECTED` et `CANCELLED` sont finaux.

## Fonctions PostgreSQL à implémenter en premier

| Function | Purpose | Priority | Estimated Effort |
|---|---|---:|---:|
| `create_orders(address_id, lines)` | Crée une commande par restaurant en une transaction ; valide disponibilité/activation ; fige les prix ; calcule sous-total, frais, total et commissions. | P1 | 3 h |
| `restaurant_accept_order(order_id)` | Vérifie le restaurateur propriétaire ; fait passer `CREATED` à `ACCEPTED` puis à `AVAILABLE_FOR_DELIVERY`. | P1 | 1 h |
| `restaurant_reject_order(order_id, reason)` | Vérifie le propriétaire et le motif obligatoire ; passe à `REJECTED`. | P1 | 1 h |
| `accept_delivery(order_id)` | Vérifie DELIVERY actif et affecte atomiquement si la commande est encore disponible et sans livreur. | P1 | 1.5 h |
| `update_delivery_status(order_id, status)` | Autorise uniquement le livreur assigné et les transitions vers `PICKED_UP`, puis `DELIVERED`. | P1 | 1 h |
| `cancel_order(order_id)` | Autorise uniquement le client propriétaire lorsque le statut est `CREATED`. | P2 | 0.75 h |
| `update_driver_location(order_id, lat, lng)` | Enregistre la position du livreur assigné pendant la livraison. | P3 | 0.75 h |

## Déclencheurs à implémenter en premier

| Trigger / mécanisme | Purpose | Priority | Estimated Effort |
|---|---|---:|---:|
| Validation des transitions de statut | Rejeter toute transition non listée dans la section 9.2. | P1 | 1.5 h |
| `updated_at` | Actualiser automatiquement la date de modification. | P1 | 0.5 h |
| Webhook changement de statut | Appeler la fonction serveur de notification lors d’un changement de statut. | P3 | 1 h de configuration, hors Edge Function |

## RLS à implémenter en premier

Activer RLS sur **toutes les sept tables**. Ordre conseillé : `users`, `addresses`, `restaurants`, `categories`, `menu_items`, `orders`, `order_items`.

| Table | Lecture autorisée | Écriture autorisée | Priorité |
|---|---|---|---:|
| `users` | Chaque utilisateur lit son profil ; ADMIN lit tous les profils ; livreur lit les informations restreintes du client de ses commandes assignées. | Utilisateur modifie son profil sauf rôle/statut ; ADMIN modifie le statut ; création via inscription/fonction serveur. | P1 |
| `addresses` | Propriétaire, livreur assigné à une commande concernée, ADMIN. | Propriétaire uniquement. | P1 |
| `restaurants` | Tous pour restaurants actifs ; propriétaire et ADMIN pour tous. | Propriétaire modifie son restaurant ; ADMIN modifie tout, dont commission, frais et activation. | P1 |
| `categories` | Tous pour restaurants actifs ; propriétaire et ADMIN pour tous. | Propriétaire de ce restaurant et ADMIN. | P1 |
| `menu_items` | Tous pour restaurants actifs ; propriétaire et ADMIN pour tous. | Propriétaire de ce restaurant et ADMIN. | P1 |
| `orders` | Client pour ses commandes ; restaurateur pour son restaurant ; livreur actif pour commandes disponibles et ses commandes assignées ; ADMIN pour toutes. | Aucune écriture directe ; passer par les fonctions qui contrôlent rôle et transition. | P1 |
| `order_items` | Même règle que la commande parente. | Création uniquement par la fonction de création de commandes. | P1 |

**Test obligatoire après chaque politique :** effectuer la même lecture/écriture en tant que visiteur, CLIENT, RESTAURANT_OWNER, DELIVERY `PENDING`, DELIVERY `ACTIVE` et ADMIN. Vérifier aussi qu’un restaurateur ne peut pas remplacer l’identifiant de son restaurant pour lire ou modifier un autre restaurant.

## Index prévus par le Cahier

Créer et vérifier les index suivants après les tables :

1. `orders(client_id, created_at)` — historique client.
2. `orders(restaurant_id, status)` — commandes d’un restaurant par statut.
3. `orders(status)` — commandes disponibles / filtrage par statut.
4. `categories(restaurant_id)` — catégories d’un restaurant.
5. `menu_items(category_id)` — plats d’une catégorie.
6. `addresses(user_id)` — adresses d’un utilisateur.

---

# API / Supabase Plan

Les noms/signatures ci-dessous reprennent les opérations identifiées dans le Cahier. Les fonctions SQL sont des RPC PostgreSQL appelées par les applications. Le Cahier décrit les fonctions Edge par leur rôle ; leur nom d’implémentation peut rester un détail technique.

## RPC functions

| RPC | Purpose | Development Priority | Estimated Effort |
|---|---|---:|---:|
| `create_orders(address_id, lines)` | Création multi-restaurants transactionnelle, validation du catalogue et calcul des montants. | P1 | 3 h |
| `restaurant_accept_order(order_id)` | Acceptation du restaurant puis publication automatique `AVAILABLE_FOR_DELIVERY`. | P1 | 1 h |
| `restaurant_reject_order(order_id, reason)` | Refus avec motif obligatoire. | P1 | 1 h |
| `accept_delivery(order_id)` | Attribution atomique à un livreur actif ; erreur si déjà prise. | P1 | 1.5 h |
| `update_delivery_status(order_id, status)` | Passage à `PICKED_UP` puis `DELIVERED` par le livreur assigné. | P1 | 1 h |
| `cancel_order(order_id)` | Annulation par le client uniquement en `CREATED`. | P2 | 0.75 h |
| `update_driver_location(order_id, lat, lng)` | Enregistrement de la position du livreur pendant une livraison. | P3 | 0.75 h |

## Edge Functions

| Edge Function (rôle) | Purpose | Development Priority | Estimated Effort |
|---|---|---:|---:|
| Création sécurisée d’un compte restaurateur | Appelée depuis Administration ; crée le compte Auth, le profil `RESTAURANT_OWNER` et le rattachement au restaurant avec les droits serveur. | P2 | 2 h |
| Notification FCM | Appelée par le webhook de changement de statut ; envoie les notifications aux clients et livreurs actifs selon l’événement. | P3 | 2.5 h |

**Secrets :** `service_role`, clé serveur Firebase et mot de passe initial ne doivent jamais être intégrés dans React ou Android. Les conserver dans les secrets serveur. Les applications utilisent uniquement la clé publique `anon`.

## Realtime

| Realtime subscription | Purpose | Development Priority | Estimated Effort |
|---|---|---:|---:|
| `orders` pour le Web Restaurant | Faire apparaître les nouvelles commandes du restaurant et rafraîchir la liste/détail après changement de statut. | P1 | 1 h |
| `orders` pour Android Livreur | Actualiser les commandes `AVAILABLE_FOR_DELIVERY` visibles par les livreurs actifs. | P1 | 1 h |
| `orders` pour Android Client | Actualiser le statut et les coordonnées du livreur sur le suivi. | P3 | 1 h |

## Storage buckets

- Préparer le stockage Supabase des images du restaurant : logo, couverture et images des plats.
- Autoriser JPEG et PNG, maximum 2 Mo par image.
- Limiter l’écriture au propriétaire du restaurant concerné ; lecture conforme à la visibilité du restaurant/menu.
- Enregistrer uniquement l’URL dans `logo_url`, `cover_url` et `image_url`.
- Le Cahier ne fixe pas le nom du bucket : ne pas créer plusieurs espaces ou règles métier additionnels sans nécessité. Documenter le nom retenu dans la configuration du projet.

## External services déjà prévus

| Service | Usage | Priority | Estimated Effort |
|---|---|---:|---:|
| MapLibre + OpenFreeMap | Sélection d’adresse Client, position du restaurant, cartes Client/Livreur, suivi GPS. | P2 pour sélection/adresses ; P3 pour suivi live | 2–3 h de configuration/intégration initiale |
| Firebase Cloud Messaging | Notifications Client sur l’évolution des commandes et notifications livreurs actifs pour les nouvelles commandes disponibles. | P3 | 2.5 h + tests sur appareils |

---

# Testing Strategy

## Unit Tests

Tester les règles métier au plus près de PostgreSQL, là où le Cahier place les règles critiques :

- Les enums n’acceptent que les rôles, statuts utilisateur et statuts commande définis.
- `create_orders` calcule correctement les quantités, prix unitaires figés, sous-total, frais, total et bénéfice.
- `create_orders` crée une commande par restaurant dans une seule transaction.
- Une commande est refusée si le restaurant est inactif ou si un plat n’est plus disponible.
- `cancel_order` fonctionne uniquement pour le propriétaire en `CREATED`.
- `restaurant_reject_order` refuse un motif vide.
- `restaurant_accept_order` n’accepte que les commandes `CREATED` du restaurant concerné.
- `accept_delivery` refuse un compte non actif et empêche la double affectation.
- `update_delivery_status` n’autorise que le livreur assigné et les transitions autorisées.
- `update_driver_location` refuse un autre livreur et une livraison terminée.
- Les déclencheurs refusent toute transition non autorisée et actualisent `updated_at`.

## Integration Tests

| Test | Résultat attendu |
|---|---|
| Supabase Auth + profil Users | Le rôle et le statut correspondent au type de compte ; aucun mot de passe dans `users`. |
| RLS par rôle sur les sept tables | Chaque rôle lit/écrit uniquement les données prévues par la section 14.5. |
| Web Restaurant → catalogue Client | Catégories, plats, disponibilité et images créés sur le Web apparaissent côté Client. |
| Client → `create_orders` → Restaurant | La commande est créée et apparaît en temps réel dans le restaurant concerné. |
| Restaurant → `restaurant_accept_order` → Livreur | La commande passe à `AVAILABLE_FOR_DELIVERY` et devient visible aux livreurs actifs. |
| Deux livreurs → `accept_delivery` simultanément | Un seul obtient la commande ; l’autre reçoit « commande déjà prise ». |
| Livreur → statut → Client | `PICKED_UP` puis `DELIVERED` sont visibles côté Client ; les transitions invalides sont refusées. |
| GPS → Realtime → Client | Les coordonnées sauvegardées sont visibles sur la carte du Client pendant la livraison. |
| Webhook → Edge Function → FCM | Les notifications sont envoyées aux destinataires et événements prévus. |
| Admin → création restaurateur / validation livreur | Les comptes peuvent ensuite se connecter selon leur statut et rôle. |

## Manual Tests

- Visiteur : consulter liste, recherche, détail restaurant et menu sans connexion.
- Client : s’inscrire, se connecter, modifier son profil, enregistrer une adresse sur la carte, ajouter des plats de deux restaurants, modifier le panier, confirmer une commande, voir l’historique et annuler uniquement une commande en attente.
- Restaurant : se connecter, modifier ses informations, placer sa position, gérer catégories/plats/images, recevoir une commande, accepter une commande, refuser une autre avec motif.
- Livreur : s’inscrire, constater l’attente de validation, se connecter après validation, voir les commandes, en accepter une, voir les détails, partager sa position, récupérer puis livrer.
- Admin : se connecter, consulter dashboard, utilisateurs, restaurants et commandes, créer un restaurateur, valider/refuser/suspendre un livreur, modifier commission/frais et vérifier les nouvelles commandes.
- Sécurité : essayer un accès non autorisé par requête directe, pas seulement en cliquant dans l’interface.
- Réseau : tester au moins une perte de connexion et la reprise d’une mise à jour de statut.
- Android : tester les permissions de localisation et de notification sur les appareils de démonstration.

## Demo Scenario

Préparer deux restaurants actifs avec catégories/plats, deux comptes restaurateurs, un compte ADMIN et un compte livreur `ACTIVE`. Le deuxième restaurant et les comptes peuvent être préparés avant la répétition ; ils doivent rester des données réelles du même projet Supabase.

1. **Administration :** se connecter avec ADMIN ; montrer le dashboard ; vérifier les deux restaurants actifs, les paramètres de commission/frais et le livreur validé. Créer un compte restaurateur si ce parcours doit être montré.
2. **Client sans compte :** ouvrir Android Client sans connexion ; rechercher les restaurants ; ouvrir les deux détails et consulter les menus.
3. **Client connecté :** s’inscrire/se connecter ; ajouter au panier au moins un plat du Restaurant A et un plat du Restaurant B.
4. **Adresse :** placer le repère sur la carte, vérifier l’adresse proposée et enregistrer la latitude/longitude.
5. **Confirmation :** vérifier le récapitulatif séparé par restaurant, les frais de chaque restaurant et le paiement à la livraison ; confirmer une seule fois.
6. **Contrôle en base :** montrer que deux commandes `CREATED` existent, avec leurs `OrderItems`, montants et bénéfices calculés.
7. **Restaurant A :** ouvrir le Web Restaurant A ; montrer la commande reçue en temps réel ; ouvrir le détail et accepter.
8. **Restaurant B :** ouvrir le Web Restaurant B ; ouvrir la seconde commande et la refuser avec un motif obligatoire.
9. **Client :** montrer la mise à jour de la première commande et le motif de refus de la seconde ; vérifier que l’annulation n’est plus disponible pour la commande acceptée.
10. **Livreur :** montrer qu’un livreur `PENDING` ne voit aucune commande (si l’inscription fait partie de la présentation), puis se connecter avec le livreur validé ; afficher la commande disponible.
11. **Affectation :** accepter la commande du Restaurant A ; montrer le statut `ASSIGNED` et l’identifiant du livreur. Montrer séparément le test de concurrence où un deuxième livreur reçoit « commande déjà prise ».
12. **Livraison :** passer à `PICKED_UP`, démarrer/montrer le partage de position, puis afficher les mises à jour sur la carte Client.
13. **Finalisation :** passer à `DELIVERED`, montrer le statut final, l’arrêt du partage GPS et les notifications reçues.
14. **Administration :** montrer que le dashboard et la liste de commandes reflètent les données finales.

**Préparation obligatoire :** vérifier les comptes, mots de passe de démonstration, autorisations Android, clé Maps, quotas, connexion Internet et données avant le jour de soutenance. Ne pas dépendre d’une saisie imprévisible pendant la démonstration.

---

# Scope Control

La classification ci-dessous reprend l’ordre de priorité de la section 19.1 du Cahier. La catégorie « Nice To Have » représente ici le **dernier niveau de priorité du MVP**, et non une fonctionnalité ajoutée au Cahier ni une garantie qu’elle est facultative pour tous les critères d’acceptation.

## Must Have

**Priorité 1 officielle — socle :**

- Authentification centralisée et accès selon les quatre rôles.
- Création initiale du compte ADMIN.
- Création des profils et gestion des statuts des comptes.
- Consultation des restaurants actifs et de leurs menus.
- Gestion des informations du restaurant, catégories et plats nécessaires à l’exploitation du catalogue.
- Réception, consultation, acceptation ou refus d’une commande par le restaurant ; motif obligatoire en cas de refus.
- Création et contrôle du cycle de vie d’une commande.
- Publication des commandes acceptées aux livreurs.
- Inscription livreur en `PENDING`, validation ADMIN et blocage avant validation.
- Liste des commandes disponibles pour les livreurs actifs.
- Affectation atomique d’une commande à un seul livreur.
- Mise à jour `ASSIGNED` → `PICKED_UP` → `DELIVERED` par le livreur assigné.
- RLS active sur les sept tables ; aucune écriture directe sur `orders`/`order_items` hors fonctions prévues.
- Paiement à la livraison uniquement.

## Should Have

**Priorité 2 officielle :**

- Panier multi-restaurants et transaction unique créant une commande par restaurant.
- Choix et gestion des adresses client.
- Calcul et conservation des sous-totaux, frais de livraison, totaux et bénéfices.
- Annulation client tant que la commande est `CREATED`.
- Tableau de bord et gestion administrative détaillée.
- Création des comptes restaurateurs par ADMIN et rattachement à un restaurant.
- Gestion des utilisateurs, restaurants, livreurs et commandes depuis Administration.
- Paramétrage des commissions et frais de livraison par restaurant.
- Historique des commandes et gestion du profil client.

## Nice To Have — priorité 3 du Cahier, à finaliser après le cycle métier

Ces éléments restent inclus dans le périmètre décrit du MVP et apparaissent dans les critères d’acceptation. Les traiter après le socle P1/P2 :

- Carte de suivi de livraison avec position du livreur en temps réel.
- Partage périodique de la position GPS pendant une livraison active.
- Notifications push FCM pour les événements de commande et les nouvelles commandes disponibles pour les livreurs actifs.

**Repli explicitement autorisé par le Cahier :** si les intégrations temps réel GPS/Maps ou FCM mettent le planning en danger, conserver les mises à jour de statut visibles dans les applications et afficher la position par rafraîchissement périodique. Ne pas remplacer le cycle de commande par une simulation locale.

---

# Emergency Plan

## Si le planning prend du retard

### Simplifier

- Garder les écrans fonctionnels avec les champs et actions spécifiés, sans animation ni décoration non nécessaire.
- Réutiliser les composants de liste, formulaires, cartes et affichage de statut dans chaque application lorsque c’est possible.
- Garder les filtres explicitement demandés, mais éviter des interactions supplémentaires non présentes dans le Cahier.
- Pour le GPS, utiliser le repli prévu : position rafraîchie périodiquement et statut visible dans l’application.
- Pour FCM, conserver Realtime et les statuts visibles dans l’application si la livraison push échoue.
- Réduire la sophistication des cartes : afficher les repères restaurant, adresse client et position demandée sans ajouter de calcul d’itinéraire non spécifié.
- Utiliser un jeu de données de démonstration préparé, avec deux restaurants actifs, leurs menus et les comptes nécessaires.

### Reporter en dernier

- Finition visuelle non nécessaire à la compréhension d’un écran.
- FCM complet si la configuration Firebase bloque le parcours : garder les mises à jour Realtime dans l’application, comme indiqué par le Cahier.
- Suivi GPS en direct si la permission ou la configuration Maps bloque : utiliser le rafraîchissement périodique prévu.
- Ajustements non bloquants du dashboard après vérification des indicateurs essentiels.

### Ne jamais supprimer

- La base partagée et les sept tables définies.
- Les quatre rôles, Auth centralisée et RLS sur toutes les tables.
- Les contrôles de statut et de propriété côté base de données.
- La création transactionnelle des commandes multi-restaurants lorsque le scénario multi-restaurants est présenté.
- Les montants calculés en base et figés au moment de la commande.
- Le motif obligatoire du refus.
- La règle d’annulation uniquement en `CREATED`.
- L’affectation atomique à un seul livreur.
- Le contrôle qui réserve les mises à jour de livraison au livreur assigné.
- Le paiement à la livraison ; aucune saisie bancaire ni paiement en ligne.
- La protection des secrets et l’absence de `service_role` dans les clients.
- Le scénario complet de commande et livraison utilisé devant le jury.

---

# Final Checklist

À utiliser pendant Day 11 (23 novembre), puis à revérifier le 24 novembre avant la livraison.

## Supabase et base de données

- [x] Le projet Supabase unique est opérationnel.
- [x] Les migrations SQL sont versionnées dans le dépôt.
- [x] Les trois enums ont exactement les valeurs du Cahier.
- [x] La table `users` référence `auth.users(id)` et ne contient aucun mot de passe.
- [x] La table `addresses` contient latitude et longitude obligatoires.
- [x] La table `restaurants` contient propriétaire, coordonnées, commission, frais et activation.
- [x] Les tables `categories` et `menu_items` respectent les relations et règles de suppression.
- [x] La table `orders` contient les statuts, montants, motif et colonnes de position requis.
- [x] La table `order_items` conserve quantité, prix unitaire et commission de ligne.
- [x] Les montants utilisent trois décimales en DT.
- [x] Les six index de la section 14.6 sont créés.
- [x] Les déclencheurs de validation des statuts et `updated_at` fonctionnent.
- [x] Les sept tables ont RLS activée.
- [x] Les politiques RLS ont été testées pour visiteur et chaque rôle.

## Authentification et sécurité

- [x] Le compte ADMIN est initialisé et peut se connecter.
- [ ] Un client peut s’inscrire et se connecter.
- [ ] Un livreur s’inscrit en `PENDING`.
- [x] Un livreur `PENDING` ou `SUSPENDED` ne peut pas consulter les commandes.
- [x] Un compte restaurateur est créé par ADMIN via fonction serveur.
- [x] Chaque application bloque les rôles non autorisés.
- [x] Un CLIENT ne peut pas effectuer une opération ADMIN par appel direct.
- [x] Un restaurateur ne peut lire/modifier que son restaurant.
- [x] Seul le livreur assigné peut changer le statut ou la position.
- [x] Les changements de commande ne sont pas faits par écriture directe depuis les applications.
- [x] `service_role`, secrets Firebase et mots de passe initiaux sont absents du code client.
- [x] Les clés d’API sont protégées et les communications utilisent HTTPS.

## Web Administration

- [x] A-01 Connexion terminé.
- [x] A-02 Tableau de bord terminé et chiffres vérifiés.
- [x] A-03 Utilisateurs : filtres, suspension et réactivation testés.
- [x] A-04 Restaurants : création, modification, activation/désactivation et paramètres financiers testés.
- [x] A-05 Comptes restaurateurs : création Auth et rattachement testés.
- [x] A-06 Comptes livreurs : validation, refus et suspension testés.
- [x] A-07 Commandes : filtres et détail testés.

## Web Restaurant

- [x] R-01 Connexion réservée au restaurateur.
- [x] R-02 Commandes : liste et réception Realtime testées.
- [x] R-03 Détail : montants et motif obligatoire testés.
- [x] R-04 Mon restaurant : informations, position et images testées.
- [x] R-05 Catégories : création, modification, suppression testées.
- [x] R-06 Plats : création, modification, disponibilité, image et suppression/règle d’indisponibilité testées.
- [x] Les images acceptées sont JPEG/PNG et ne dépassent pas 2 Mo.
- [x] Un restaurateur ne peut pas accéder aux ressources Storage d’un autre restaurant.

## Android Client

- [x] C-01 Démarrage/session terminé.
- [x] C-02 Accueil/recherche publique terminé.
- [x] C-03 Détail restaurant/menu terminé.
- [x] C-04 Fiche plat terminée.
- [x] C-05 Panier regroupé par restaurant terminé.
- [x] C-06 Connexion terminée.
- [x] C-07 Inscription terminée.
- [x] C-08 Choix d’adresse sur carte terminé.
- [x] C-09 Récapitulatif et paiement à la livraison terminés.
- [x] C-10 Historique terminé.
- [x] C-11 Suivi, statut, carte, motif et bouton annuler conditionnel terminés.
- [x] C-12 Profil terminé.
- [x] C-13 Mes adresses terminé.
- [x] Le panier reste disponible après redirection vers connexion.
- [x] Le panier multi-restaurants génère une commande par restaurant dans une seule transaction.
- [x] L’annulation est possible uniquement en `CREATED`.

## Android Livreur

- [x] L-01 Démarrage/session terminé.
- [x] L-02 Connexion terminée.
- [x] L-03 Inscription livreur terminée.
- [x] L-04 État en attente/suspendu terminé.
- [x] L-05 Commandes disponibles terminé.
- [x] L-06 Détail et acceptation terminés.
- [x] L-07 Mes livraisons terminé.
- [x] L-08 Livraison en cours, carte, GPS et transitions terminés.
- [x] L-09 Profil terminé.
- [x] L’acceptation est atomique et le test concurrent réussit.
- [x] La position n’est partagée qu’avec consentement pendant une livraison active.
- [x] Le partage de position s’arrête après `DELIVERED`.

## RPC, Realtime, Storage, Maps et FCM

- [x] `create_orders` est transactionnelle et vérifie restaurant actif/plats disponibles.
- [x] `cancel_order` contrôle le propriétaire et `CREATED`.
- [x] `restaurant_accept_order` vérifie le restaurant et publie la commande aux livreurs.
- [x] `restaurant_reject_order` exige un motif.
- [x] `accept_delivery` garantit un seul livreur.
- [x] `update_delivery_status` vérifie le livreur assigné et les transitions.
- [x] `update_driver_location` vérifie le livreur assigné et la livraison active.
- [x] Le Web Restaurant reçoit les nouvelles commandes via Realtime.
- [x] Les livreurs actifs voient les commandes disponibles via Realtime.
- [x] Le Client reçoit les changements de statut/position via Realtime.
- [x] Le Storage respecte formats, taille et propriétaire.
- [x] MapLibre/OpenFreeMap fonctionne sur les appareils utilisés pour la démonstration.
- [x] Les permissions de localisation sont testées.
- [x] Le jeton FCM est enregistré dans `users.fcm_token`.
- [x] Les notifications Client et Livreur sont testées ou le repli Realtime est prêt.

## Critères d’acceptation et démonstration

- [x] CA-01 : ADMIN initialisé et connecté.
- [x] CA-02 : rôle et accès isolés ; un jeton CLIENT ne peut effectuer aucune action Admin.
- [x] CA-03 : visiteur consulte restaurants, recherche, détails et menus.
- [x] CA-04 : client inscrit, connecté et modifie son profil.
- [x] CA-05 : adresse enregistrée avec coordonnées issues du repère cartographique.
- [x] CA-06 : panier de deux restaurants crée deux commandes `CREATED` avec montants exacts.
- [x] CA-07 : annulation autorisée avant acceptation et refusée après acceptation.
- [x] CA-08 : restaurateur gère catégories/plats et images.
- [x] CA-09 : restaurateur reçoit en temps réel, accepte ou refuse avec motif.
- [x] CA-10 : livreur non validé ne voit aucune commande ; après validation il les voit.
- [x] CA-11 : deux livreurs ne peuvent pas accepter la même commande.
- [x] CA-12 : livreur assigné passe à `PICKED_UP` puis `DELIVERED` ; transition invalide refusée.
- [x] CA-13 : la position du livreur est visible sur la carte Client ou via le repli périodique prévu.
- [x] CA-14 : notifications push testées ou repli Realtime opérationnel.
- [x] CA-15 : historique client affiche les commandes et leurs statuts.
- [x] CA-16 : ADMIN crée un restaurateur, filtre utilisateurs/restaurants/commandes et gère les statuts.
- [x] CA-17 : les nouveaux taux/frais s’appliquent uniquement aux nouvelles commandes.
- [x] CA-18 : dashboard cohérent avec les données.
- [x] CA-19 : aucun paiement en ligne ; paiement affiché à la livraison.
- [x] Le scénario de démonstration complet a été répété sans erreur bloquante.
- [x] Les deux restaurants, menus, comptes et commandes de démonstration sont prêts.
- [x] Les quatre applications utilisent le même projet Supabase.
- [x] Le dépôt contient code source, migrations SQL, Cahier des Charges et PlantUML.
- [x] Les builds Web et les APK Android nécessaires à la démonstration sont produits.
- [x] La documentation et les diagrammes D1–D7 sont finalisés pour le 24 novembre.

---

## Références internes au Cahier des Charges

- Sections 1–3 : identité, architecture en quatre applications et périmètre MVP.
- Sections 6–7 : rôles et besoins fonctionnels.
- Sections 8–9 : exigences non fonctionnelles, cycle de commande, calculs, annulation, refus, affectation, GPS, FCM et images.
- Sections 10–11 : cas d’utilisation et user stories.
- Sections 13–14 : architecture, tables, relations, RLS, fonctions, déclencheurs et index.
- Section 15 : inventaire des 35 écrans.
- Sections 16–17 : contraintes techniques et sécurité.
- Section 18 : critères d’acceptation CA-01 à CA-19.
- Sections 19–20 : calendrier, priorités en cas de retard et risques.
