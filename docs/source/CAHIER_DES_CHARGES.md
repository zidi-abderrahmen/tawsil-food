**République Tunisienne**

Ministère de l'Enseignement Supérieur et de la Recherche Scientifique

**Institut Supérieur des Études Technologiques de Tozeur**

Département Technologies de l'Informatique

**PROJET DE FIN D'ÉTUDES**

Licence en Technologies de l'Informatique

Parcours : Développement des Systèmes d'Information (DSI)

**CAHIER DES CHARGES**

**TawsilFood**

_Conception et réalisation d'une plateforme de livraison de repas reliant clients, restaurants et livreurs_

| **Réalisé par**          | Zidi Abderrahmen       |
| ------------------------ | ---------------------- |
| **Encadrant académique** |                        |
| **Année universitaire**  | 2026 – 2027            |
| **Version du document**  | 1.0 – 13 novembre 2026 |

**Sommaire**

[1\. Présentation générale du projet 3](#1-présentation-générale-du-projet)

[1.1 Intitulé du projet 3](#11-intitulé-du-projet)

[1.2 Fiche signalétique 3](#12-fiche-signalétique)

[1.3 Les trois applications clientes de la plateforme 3](#13-les-trois-applications-clientes-de-la-plateforme)

[1.4 Nature du projet : un MVP 3](#14-nature-du-projet--un-mvp)

[2\. Contexte et problématique 4](#2-contexte-et-problématique)

[2.1 Contexte académique 4](#21-contexte-académique)

[2.2 Contexte métier 4](#22-contexte-métier)

[2.3 Problématique 4](#23-problématique)

[2.4 Solution proposée 4](#24-solution-proposée)

[3\. Objectifs du projet 5](#3-objectifs-du-projet)

[3.1 Objectif général 5](#31-objectif-général)

[3.2 Objectifs spécifiques 5](#32-objectifs-spécifiques)

[3.3 Périmètre du MVP 5](#33-périmètre-du-mvp)

[4\. Étude de l'existant 6](#4-étude-de-lexistant)

[4.1 Démarche 6](#41-démarche)

[4.2 Solutions analysées 6](#42-solutions-analysées)

[4.3 Synthèse et positionnement 6](#43-synthèse-et-positionnement)

[5\. Parties prenantes 7](#5-parties-prenantes)

[6\. Description détaillée des rôles utilisateurs 8](#6-description-détaillée-des-rôles-utilisateurs)

[6.1 ADMIN – Administrateur 8](#61-admin--administrateur)

[6.2 RESTAURANT_OWNER – Restaurateur 8](#62-restaurant_owner--restaurateur)

[6.3 CLIENT – Client 8](#63-client--client)

[6.4 DELIVERY – Livreur 8](#64-delivery--livreur)

[6.5 Matrice des droits 9](#65-matrice-des-droits)

[7\. Analyse des besoins fonctionnels 10](#7-analyse-des-besoins-fonctionnels)

[7.1 Besoins transverses 10](#71-besoins-transverses)

[7.2 Application Android Client 10](#72-application-android-client)

[7.3 Espace Web Restaurant 10](#73-espace-web-restaurant)

[7.4 Application Android Livreur 11](#74-application-android-livreur)

[7.5 Espace Web Administration 11](#75-espace-web-administration)

[8\. Analyse des besoins non fonctionnels 12](#8-analyse-des-besoins-non-fonctionnels)

[9\. Spécifications fonctionnelles détaillées 13](#9-spécifications-fonctionnelles-détaillées)

[9.1 Authentification et gestion des comptes 13](#91-authentification-et-gestion-des-comptes)

[9.2 Cycle de vie d'une commande 13](#92-cycle-de-vie-dune-commande)

[9.3 Panier multi-restaurants et création des commandes 14](#93-panier-multi-restaurants-et-création-des-commandes)

[9.4 Calcul des montants et bénéfice de la plateforme 14](#94-calcul-des-montants-et-bénéfice-de-la-plateforme)

[9.5 Annulation par le client 15](#95-annulation-par-le-client)

[9.6 Refus par le restaurant 15](#96-refus-par-le-restaurant)

[9.7 Affectation unique d'une commande à un livreur 15](#97-affectation-unique-dune-commande-à-un-livreur)

[9.8 Cartes et suivi GPS 16](#98-cartes-et-suivi-gps)

[9.9 Notifications push 16](#99-notifications-push)

[9.10 Gestion des images 16](#910-gestion-des-images)

[9.11 Règles de gestion récapitulatives 17](#911-règles-de-gestion-récapitulatives)

[10\. Cas d'utilisation 18](#10-cas-dutilisation)

[10.1 Liste des cas d'utilisation 18](#101-liste-des-cas-dutilisation)

[10.2 Description détaillée des cas d'utilisation principaux 19](#102-description-détaillée-des-cas-dutilisation-principaux)

[UC-01 – S'inscrire (livreur) 19](#uc-01--sinscrire-livreur)

[UC-06 – Passer une commande 19](#uc-06--passer-une-commande)

[UC-08 – Annuler une commande en attente 19](#uc-08--annuler-une-commande-en-attente)

[UC-15 – Accepter ou refuser une commande 20](#uc-15--accepter-ou-refuser-une-commande)

[UC-17 – Accepter une commande 20](#uc-17--accepter-une-commande)

[UC-18 – Mettre à jour le statut de livraison 20](#uc-18--mettre-à-jour-le-statut-de-livraison)

[UC-23 – Créer un compte restaurateur 21](#uc-23--créer-un-compte-restaurateur)

[UC-24 – Valider un compte livreur 21](#uc-24--valider-un-compte-livreur)

[11\. User Stories 22](#11-user-stories)

[11.1 Client 22](#111-client)

[11.2 Restaurateur 22](#112-restaurateur)

[11.3 Livreur 23](#113-livreur)

[11.4 Administrateur 23](#114-administrateur)

[12\. Diagrammes UML à proposer 24](#12-diagrammes-uml-à-proposer)

[13\. Architecture générale du système 25](#13-architecture-générale-du-système)

[13.1 Vue d'ensemble 25](#131-vue-densemble)

[13.2 Composants 25](#132-composants)

[13.3 Architecture interne des applications 25](#133-architecture-interne-des-applications)

[13.4 Flux principaux 26](#134-flux-principaux)

[13.5 Déploiement 26](#135-déploiement)

[14\. Architecture de la base de données 27](#14-architecture-de-la-base-de-données)

[14.1 Principes 27](#141-principes)

[14.2 Types énumérés 27](#142-types-énumérés)

[14.3 Description des tables 27](#143-description-des-tables)

[Table Users 27](#table-users)

[Table Addresses 28](#table-addresses)

[Table Restaurants 28](#table-restaurants)

[Table Categories 28](#table-categories)

[Table MenuItems 28](#table-menuitems)

[Table Orders 29](#table-orders)

[Table OrderItems 30](#table-orderitems)

[14.4 Relations entre les tables 30](#144-relations-entre-les-tables)

[14.5 Sécurité au niveau des lignes (RLS) 30](#145-sécurité-au-niveau-des-lignes-rls)

[14.6 Fonctions, déclencheurs et index 31](#146-fonctions-déclencheurs-et-index)

[14.7 Initialisation de la plateforme 31](#147-initialisation-de-la-plateforme)

[15\. Description détaillée des écrans de chaque application 32](#15-description-détaillée-des-écrans-de-chaque-application)

[15.1 Application Android Client 32](#151-application-android-client)

[15.2 Application Android Livreur 32](#152-application-android-livreur)

[15.3 Espace Web Restaurant 33](#153-espace-web-restaurant)

[15.4 Espace Web Administration 33](#154-espace-web-administration)

[16\. Contraintes techniques 34](#16-contraintes-techniques)

[16.1 Contraintes imposées 34](#161-contraintes-imposées)

[16.2 Contraintes de réalisation 34](#162-contraintes-de-réalisation)

[16.3 Contraintes d'environnement 34](#163-contraintes-denvironnement)

[17\. Exigences de sécurité 35](#17-exigences-de-sécurité)

[18\. Critères d'acceptation 36](#18-critères-dacceptation)

[18.1 Critères fonctionnels 36](#181-critères-fonctionnels)

[18.2 Critères non fonctionnels et de livraison 37](#182-critères-non-fonctionnels-et-de-livraison)

[19\. Planning prévisionnel 38](#19-planning-prévisionnel)

[19.1 Priorisation en cas de retard 38](#191-priorisation-en-cas-de-retard)

[20\. Analyse des risques du projet 40](#20-analyse-des-risques-du-projet)

[21\. Conclusion 41](#21-conclusion)

[Annexe A. Code PlantUML des diagrammes 42](#annexe-a-code-plantuml-des-diagrammes)

[A.1 D1 – Diagramme de cas d'utilisation global 42](#a1-d1--diagramme-de-cas-dutilisation-global)

[A.2 D2 – Diagramme de classes (modèle de données) 43](#a2-d2--diagramme-de-classes-modèle-de-données)

[A.3 D3 – Diagramme d'états d'une commande 44](#a3-d3--diagramme-détats-dune-commande)

[A.4 D4 – Diagramme de séquence – passation d'une commande 44](#a4-d4--diagramme-de-séquence--passation-dune-commande)

[A.5 D5 – Diagramme de séquence – acceptation concurrente d'une commande 45](#a5-d5--diagramme-de-séquence--acceptation-concurrente-dune-commande)

[A.6 D6 – Diagramme de composants – architecture générale 45](#a6-d6--diagramme-de-composants--architecture-générale)

[A.7 D7 – Diagramme d'activité – inscription et validation d'un livreur 46](#a7-d7--diagramme-dactivité--inscription-et-validation-dun-livreur)

# 1. Présentation générale du projet

## 1.1 Intitulé du projet

Le présent projet, intitulé **TawsilFood**, consiste en la conception et la réalisation d'une plateforme de livraison de repas permettant de mettre en relation trois catégories d'acteurs : les **clients** qui commandent des repas, les **restaurants** qui les préparent et les **livreurs** qui les acheminent jusqu'à l'adresse du client. Une quatrième catégorie d'acteurs, les **administrateurs**, supervise l'ensemble de la plateforme.

## 1.2 Fiche signalétique

| **Titre du projet**        | TawsilFood – plateforme de livraison de repas                 |
| -------------------------- | ------------------------------------------------------------- |
| **Nature du projet**       | Projet de Fin d'Études (PFE) – Minimum Viable Product (MVP)   |
| **Établissement**          | Institut Supérieur des Études Technologiques (ISET) de Tozeur |
| **Diplôme préparé**        | Licence en Technologies de l'Informatique – parcours DSI      |
| **Réalisé par**            | Zidi Abderrahmen (travail individuel)                         |
| **Encadrant académique**   | ………………………………………………                                            |
| **Année universitaire**    | 2026 – 2027                                                   |
| **Période de réalisation** | Du 13 novembre 2026 au 24 novembre 2026                       |
| **Mode de paiement**       | Paiement à la livraison uniquement (Cash On Delivery)         |

## 1.3 Les trois applications clientes de la plateforme

La plateforme est composée de trois applications clientes qui partagent **une base de données PostgreSQL unique**, hébergée et exposée par Supabase. L'application Web est un projet React unique qui propose deux espaces distincts selon le rôle :

| **Application cliente**     | **Type**                  | **Technologies**    | **Utilisateurs / espaces**                                              |
| --------------------------- | ------------------------- | ------------------- | ------------------------------------------------------------------------ |
| Application Web unique      | Application web           | React, Tailwind CSS | Espace Administration (ADMIN) et espace Restaurant (RESTAURANT_OWNER)   |
| Application Android Client  | Application mobile native | Jetpack Compose     | Client (CLIENT)                                                          |
| Application Android Livreur | Application mobile native | Jetpack Compose     | Livreur (DELIVERY)                                                       |

## 1.4 Nature du projet : un MVP

Le projet vise la réalisation d'un **produit minimum viable (MVP)** fonctionnel. Seules les fonctionnalités essentielles au bon fonctionnement de la plateforme sont retenues. Le périmètre est volontairement maîtrisé afin de garantir, dans le délai imparti, une plateforme qui fonctionne de bout en bout : de la consultation d'un restaurant par le client jusqu'à la livraison du repas.

# 2. Contexte et problématique

## 2.1 Contexte académique

Ce projet s'inscrit dans le cadre du Projet de Fin d'Études de la Licence en Technologies de l'Informatique, parcours Développement des Systèmes d'Information (DSI), à l'Institut Supérieur des Études Technologiques de Tozeur, au titre de l'année universitaire 2026-2027. Il est destiné à être présenté devant un jury universitaire et sert de document de référence tout au long du développement.

## 2.2 Contexte métier

La commande de repas en ligne est devenue une habitude de consommation courante. Les applications de livraison ont transformé la relation entre les restaurants et leurs clients en offrant la consultation des menus, la commande à distance et le suivi de la livraison. En Tunisie, le paiement à la livraison demeure un mode de règlement très répandu, ce qui le rend particulièrement adapté à un premier produit.

Ce fonctionnement fait intervenir plusieurs acteurs aux besoins différents : le client souhaite commander simplement et savoir où en est sa commande ; le restaurateur doit gérer son menu et traiter les commandes reçues ; le livreur doit identifier les commandes à livrer et signaler leur avancement ; l'administrateur doit garder le contrôle de la plateforme.

## 2.3 Problématique

La problématique à laquelle répond ce projet est la suivante :

_Comment concevoir et réaliser, dans un délai court et avec des ressources limitées, une plateforme de livraison de repas fonctionnelle, reposant sur une base de données unique partagée par trois applications clientes — une application Web et deux applications Android —, garantissant la cohérence du cycle de vie des commandes, la sécurité des données par rôle et le suivi en temps réel des livraisons ?_

Cette problématique soulève plusieurs questions techniques : comment gérer plusieurs rôles à partir d'une authentification centralisée ? comment empêcher que deux livreurs prennent la même commande simultanément ? comment permettre à un client de commander auprès de plusieurs restaurants dans un même panier ? comment transmettre en temps réel la position du livreur et les notifications d'avancement ?

## 2.4 Solution proposée

TawsilFood propose une architecture centrée sur Supabase (authentification, base PostgreSQL, temps réel, stockage de fichiers et fonctions serveur) consommée par une application Web React unique, organisée en espaces Administration et Restaurant, et deux applications Android en Jetpack Compose. Les règles critiques (transitions de statut, affectation d'un livreur, calcul des montants) sont appliquées côté base de données afin de rester cohérentes quelle que soit l'application qui les déclenche.

# 3. Objectifs du projet

## 3.1 Objectif général

Réaliser un MVP fonctionnel de plateforme de livraison de repas permettant à un client de commander auprès de restaurants partenaires et de suivre la livraison, à un restaurant de traiter les commandes, à un livreur de les prendre en charge, et à un administrateur de superviser l'ensemble.

## 3.2 Objectifs spécifiques

- Mettre en place une **authentification centralisée** avec gestion de quatre rôles : ADMIN, RESTAURANT_OWNER, CLIENT et DELIVERY.
- Permettre au client de **consulter librement** les restaurants et les menus, et de **s'authentifier uniquement pour commander**.
- Permettre au client de composer un **panier multi-restaurants** et de passer commande avec **paiement à la livraison**.
- Permettre au restaurateur de gérer son restaurant, ses catégories, ses plats (avec images) et de **accepter ou refuser** les commandes.
- Permettre au livreur, après validation de son compte par l'administrateur, de consulter les commandes disponibles, d'en **accepter une** et de mettre à jour le statut de la livraison.
- Garantir qu'**une commande ne peut jamais être acceptée simultanément par plusieurs livreurs**.
- Offrir au client et au livreur une **carte** avec **suivi de la position du livreur** et des **notifications push**.
- Offrir à l'administrateur un **tableau de bord** et les outils de gestion globale de la plateforme.
- Calculer pour chaque commande le **montant total** (plats et frais de livraison) ainsi que le **bénéfice de la plateforme**.

## 3.3 Périmètre du MVP

**Inclus dans le périmètre :** les trois applications clientes décrites en section 1.3 — une application Web avec deux espaces selon le rôle et deux applications Android —, les fonctionnalités détaillées en sections 7 et 9, le suivi cartographique du livreur et les notifications push.

**Exclus du périmètre :** le paiement en ligne (seul le paiement à la livraison est supporté) ainsi que toute fonctionnalité non décrite dans le présent cahier des charges.

# 4. Étude de l'existant

## 4.1 Démarche

L'étude de l'existant s'appuie sur des informations publiques relatives aux principales solutions de livraison de repas ayant opéré ou opérant sur le marché tunisien. Elle ne prétend pas être exhaustive ; elle vise à situer le projet par rapport aux solutions connues et à en dégager les enseignements.

## 4.2 Solutions analysées

| **Solution**   | **Présentation**                                                                                                                                                                                                                        | **Enseignements pour le projet**                                                                                                                                                              |
| -------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Glovo          | Plateforme de livraison à la demande d'origine espagnole, très présente en Tunisie ; elle arrivait en tête des applications de livraison de repas les plus téléchargées en Tunisie au troisième trimestre 2024 (source : Sensor Tower). | Référence du marché : catalogue de restaurants, commande depuis une application mobile et suivi de la livraison. Solution propriétaire, non adaptable, reposant sur un modèle de commissions. |
| Yassir Express | Service de livraison de l'application Yassir, figurant parmi les applications de livraison de repas les plus téléchargées en Tunisie au premier trimestre 2022 (source : Sensor Tower).                                                 | Illustre l'intégration de la livraison de repas dans un écosystème de services plus large. Solution propriétaire.                                                                             |
| Jumia Food     | Service de livraison de repas lancé en 2019 en Tunisie ; Jumia a annoncé l'arrêt de cette activité en décembre 2023 pour se concentrer sur la livraison de biens.                                                                       | Montre que le modèle économique de la livraison de repas est exigeant et qu'un périmètre fonctionnel maîtrisé est préférable à une offre trop large.                                          |

## 4.3 Synthèse et positionnement

Les solutions existantes sont des plateformes commerciales fermées : un restaurant ou une structure souhaitant disposer de sa propre plateforme ne peut ni les adapter à ses règles, ni maîtriser ses données. Les principaux enseignements retenus pour le projet sont les suivants :

- la **séparation nette des rôles** (client, restaurant, livreur, administrateur), chacun disposant d'une interface dédiée ;
- la **consultation libre** du catalogue avant toute authentification, afin de faciliter l'adoption ;
- le **suivi de la commande** et de la livraison, attendu par les utilisateurs ;
- le **contrôle de l'administrateur** sur l'intégration des restaurants et des livreurs.

TawsilFood reprend ces principes essentiels dans un MVP ouvert et maîtrisé de bout en bout, dont l'architecture, les données et les règles de gestion sont entièrement documentées dans le présent cahier des charges.

# 5. Parties prenantes

| **Partie prenante**                     | **Rôle dans le projet**                                                        | **Attentes principales**                                                              |
| --------------------------------------- | ------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------- |
| Étudiant développeur (Zidi Abderrahmen) | Maîtrise d'œuvre : analyse, conception, développement, tests et documentation. | Livrer un MVP fonctionnel dans le délai imparti et soutenir le projet devant le jury. |
| Encadrant académique                    | Encadrement et validation du travail.                                          | Un projet conforme aux exigences académiques d'un PFE.                                |
| Jury universitaire                      | Évaluation du projet lors de la soutenance.                                    | Un document rigoureux et une application fonctionnelle démontrable.                   |
| Administrateur de la plateforme         | Supervision, gestion des comptes et des restaurants.                           | Contrôle complet de la plateforme et visibilité sur les commandes.                    |
| Restaurateurs                           | Fournisseurs des repas, gérés via un compte créé par l'administrateur.         | Gérer simplement leur menu et traiter rapidement les commandes reçues.                |
| Livreurs                                | Acheminement des commandes jusqu'aux clients.                                  | Voir les commandes disponibles, en prendre une et signaler l'avancement.              |
| Clients                                 | Utilisateurs finaux qui commandent des repas.                                  | Parcourir les menus, commander simplement, suivre la commande.                        |

Dans le cadre du PFE, l'étudiant assume à la fois les rôles de maîtrise d'ouvrage (rédaction du besoin) et de maîtrise d'œuvre (réalisation), sous la supervision de l'encadrant académique.

# 6. Description détaillée des rôles utilisateurs

La plateforme distingue quatre rôles, portés par une authentification centralisée. Le rôle de chaque utilisateur est enregistré dans la base de données et détermine l'application ou l'espace par rôle auquel il a accès, ainsi que les données autorisées.

## 6.1 ADMIN – Administrateur

| **Création du compte**   | Créé automatiquement lors de l'initialisation de la plateforme.                                                                                                 |
| ------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Application utilisée** | Espace Administration de l'application Web unique.                                                                                                             |
| **Responsabilités**      | Gestion des utilisateurs, des restaurants, des comptes restaurateurs et des livreurs ; consultation de toutes les commandes ; gestion globale de la plateforme. |
| **Particularité**        | Valide ou suspend les comptes livreurs ; crée les comptes restaurateurs.                                                                                        |

## 6.2 RESTAURANT_OWNER – Restaurateur

| **Création du compte**   | Compte créé par l'administrateur : le restaurant rejoint la plateforme en contactant l'administrateur.                                              |
| ------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Application utilisée** | Espace Restaurant de l'application Web unique.                                                                                                      |
| **Responsabilités**      | Gestion des informations du restaurant, des catégories et des plats (avec images) ; gestion des commandes reçues (acceptation ou refus avec motif). |
| **Limite**               | N'accède qu'aux données de son propre restaurant.                                                                                                   |

## 6.3 CLIENT – Client

| **Création du compte**    | Inscription libre depuis l'application Android Client.                                                                                                                                              |
| ------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Application utilisée**  | Application Android Client.                                                                                                                                                                         |
| **Sans authentification** | Consulter et rechercher les restaurants, consulter les menus et les détails d'un restaurant.                                                                                                        |
| **Avec authentification** | Gérer son profil et ses adresses, gérer son panier, passer commande, annuler une commande en attente, consulter son historique, suivre ses commandes (statut et carte), recevoir des notifications. |
| **Limite**                | N'accède qu'à ses propres données (profil, adresses, commandes).                                                                                                                                    |

## 6.4 DELIVERY – Livreur

| **Création du compte**   | Le livreur crée lui-même son compte ; celui-ci reste en attente (PENDING) jusqu'à sa validation par l'administrateur.                                                                                             |
| ------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Application utilisée** | Application Android Livreur.                                                                                                                                                                                      |
| **Authentification**     | Obligatoire avant toute utilisation de l'application ; l'accès aux commandes n'est possible qu'avec un compte validé (ACTIVE).                                                                                    |
| **Responsabilités**      | Consulter les commandes disponibles, accepter une commande, consulter les détails d'une livraison, mettre à jour le statut (assignée, récupérée, livrée), partager sa position GPS et recevoir des notifications. |

## 6.5 Matrice des droits

| **Fonctionnalité**                                 | **Visiteur** | **CLIENT** | **RESTAURANT_OWNER** | **DELIVERY**      | **ADMIN** |
| -------------------------------------------------- | ------------ | ---------- | -------------------- | ----------------- | --------- |
| Consulter restaurants et menus                     | ✔            | ✔          | —                    | —                 | ✔         |
| Passer / annuler / suivre une commande             | —            | ✔          | —                    | —                 | —         |
| Gérer son restaurant, catégories, plats            | —            | —          | ✔                    | —                 | —         |
| Accepter / refuser une commande (restaurant)       | —            | —          | ✔                    | —                 | —         |
| Consulter les commandes de son restaurant          | —            | —          | ✔                    | —                 | ✔         |
| Consulter les commandes disponibles                | —            | —          | —                    | ✔ (compte validé) | ✔         |
| Accepter une livraison et mettre à jour son statut | —            | —          | —                    | ✔ (compte validé) | —         |
| Gérer utilisateurs, restaurants, livreurs          | —            | —          | —                    | —                 | ✔         |
| Consulter toutes les commandes et le dashboard     | —            | —          | —                    | —                 | ✔         |

# 7. Analyse des besoins fonctionnels

Les besoins fonctionnels sont regroupés par domaine. Chaque besoin est identifié par un code (BF-xx) réutilisé dans les critères d'acceptation (section 18).

## 7.1 Besoins transverses

| **ID** | **Besoin**                                                                                                                   | **Acteur**      |
| ------ | ---------------------------------------------------------------------------------------------------------------------------- | --------------- |
| BF-01  | Authentification centralisée pour les quatre rôles.                                                                          | Tous            |
| BF-02  | Gestion des rôles utilisateurs (ADMIN, RESTAURANT_OWNER, CLIENT, DELIVERY) et restriction des accès selon le rôle.           | Système         |
| BF-03  | Création automatique du compte ADMIN lors de l'initialisation de la plateforme.                                              | Système         |
| BF-04  | Gestion du statut d'un compte (PENDING, ACTIVE, SUSPENDED).                                                                  | Système / Admin |
| BF-05  | Calcul automatique du sous-total, du total (frais de livraison inclus) et du bénéfice de la plateforme pour chaque commande. | Système         |
| BF-06  | Application des transitions de statut autorisées et interdiction de l'affectation d'une commande à plusieurs livreurs.       | Système         |

## 7.2 Application Android Client

| **ID** | **Besoin**                                                                                  | **Authentification** |
| ------ | ------------------------------------------------------------------------------------------- | -------------------- |
| BF-C01 | Consulter la liste des restaurants.                                                         | Non requise          |
| BF-C02 | Rechercher des restaurants.                                                                 | Non requise          |
| BF-C03 | Consulter les détails d'un restaurant.                                                      | Non requise          |
| BF-C04 | Consulter le menu d'un restaurant (catégories et plats).                                    | Non requise          |
| BF-C05 | S'inscrire.                                                                                 | —                    |
| BF-C06 | S'authentifier.                                                                             | —                    |
| BF-C07 | Gérer son profil.                                                                           | Requise              |
| BF-C08 | Gérer ses adresses de livraison, la position étant choisie sur la carte.                    | Requise              |
| BF-C09 | Ajouter des plats au panier, le panier pouvant contenir des plats de plusieurs restaurants. | Requise              |
| BF-C10 | Passer une commande avec paiement à la livraison.                                           | Requise              |
| BF-C11 | Annuler une commande tant qu'elle est en attente (statut CREATED).                          | Requise              |
| BF-C12 | Consulter l'historique des commandes.                                                       | Requise              |
| BF-C13 | Suivre le statut d'une commande, avec carte et position du livreur en temps réel.           | Requise              |
| BF-C14 | Recevoir des notifications push sur l'évolution des commandes.                              | Requise              |

## 7.3 Espace Web Restaurant

Cette interface est l'espace `RESTAURANT_OWNER` de l'application Web unique décrite en section 1.3 ; elle reste distincte de l'espace Administration par son rôle et ses écrans, mais n'est pas un projet Web séparé.

| **ID** | **Besoin**                                                                                                 |
| ------ | ---------------------------------------------------------------------------------------------------------- |
| BF-R01 | S'authentifier.                                                                                            |
| BF-R02 | Gérer les informations du restaurant (nom, description, adresse, position sur la carte, logo, couverture). |
| BF-R03 | Gérer les catégories du menu (créer, modifier, supprimer).                                                 |
| BF-R04 | Gérer les plats (créer, modifier, supprimer, rendre disponible ou indisponible).                           |
| BF-R05 | Téléverser des images (logo, couverture, plats).                                                           |
| BF-R06 | Consulter les commandes du restaurant et leur détail.                                                      |
| BF-R07 | Accepter une commande reçue.                                                                               |
| BF-R08 | Refuser une commande en indiquant le motif du refus.                                                       |
| BF-R09 | Être informé en temps réel de l'arrivée d'une nouvelle commande.                                           |

## 7.4 Application Android Livreur

| **ID** | **Besoin**                                                             |
| ------ | ---------------------------------------------------------------------- |
| BF-L01 | Créer un compte livreur (compte en attente de validation).             |
| BF-L02 | S'authentifier (obligatoire avant toute utilisation).                  |
| BF-L03 | Consulter les commandes disponibles.                                   |
| BF-L04 | Accepter une commande disponible.                                      |
| BF-L05 | Consulter les détails d'une livraison.                                 |
| BF-L06 | Mettre à jour le statut de la livraison : assignée, récupérée, livrée. |
| BF-L07 | Partager sa position GPS pendant une livraison et visualiser la carte. |
| BF-L08 | Recevoir des notifications push (nouvelles commandes disponibles).     |

## 7.5 Espace Web Administration

Cette interface est l'espace `ADMIN` de la même application Web unique ; elle reste distincte de l'espace Restaurant par son rôle et ses écrans.

| **ID** | **Besoin**                                                                            |
| ------ | ------------------------------------------------------------------------------------- |
| BF-A01 | S'authentifier et accéder à un tableau de bord (indicateurs de la plateforme).        |
| BF-A02 | Gérer les utilisateurs (consulter, suspendre, réactiver).                             |
| BF-A03 | Gérer les restaurants (créer, modifier, activer, désactiver).                         |
| BF-A04 | Gérer les comptes restaurateurs (création du compte et rattachement à un restaurant). |
| BF-A05 | Gérer les comptes livreurs (valider, refuser, suspendre).                             |
| BF-A06 | Consulter toutes les commandes de la plateforme.                                      |
| BF-A07 | Paramétrer pour chaque restaurant le taux de commission et les frais de livraison.    |

# 8. Analyse des besoins non fonctionnels

| **Catégorie**         | **Exigence**                                                                                                                                                                                                                        |
| --------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Performance           | Chargement de la liste des restaurants et d'un menu en quelques secondes sur une connexion mobile ordinaire ; répercussion d'un changement de statut de commande sur les écrans concernés en quelques secondes grâce au temps réel. |
| Cohérence des données | Les opérations critiques (création de commandes, changement de statut, affectation d'un livreur) sont exécutées de façon atomique dans la base de données.                                                                          |
| Sécurité              | Authentification par jeton, contrôle d'accès par rôle au niveau de la base de données, secrets non exposés aux clients (voir section 17).                                                                                           |
| Disponibilité         | Services managés par Supabase ; aucune infrastructure serveur à administrer dans le cadre du MVP.                                                                                                                                   |
| Ergonomie             | Interfaces claires et cohérentes, navigation simple, messages d'erreur compréhensibles, application Web adaptée aux écrans d'ordinateur et de tablette, applications Android respectant les conventions de Material Design.       |
| Compatibilité         | Applications web compatibles avec les navigateurs récents (Chrome, Firefox, Edge) ; applications Android compatibles avec Android 8.0 (API 26) et versions supérieures.                                                             |
| Maintenabilité        | Code organisé par fonctionnalité, architecture MVVM côté Android, composants React réutilisables, schéma de base de données versionné par scripts de migration SQL, gestion du code source avec Git.                                |
| Évolutivité           | Base PostgreSQL standard et services Supabase permettant d'ajouter ultérieurement des fonctionnalités (par exemple le paiement en ligne) sans refonte de l'architecture.                                                            |
| Traçabilité           | Horodatage des créations et modifications (created_at, updated_at) sur les entités principales.                                                                                                                                     |
| Confidentialité       | Protection des données personnelles des utilisateurs conformément à la loi organique n° 2004-63 du 27 juillet 2004 relative à la protection des données à caractère personnel.                                                      |

# 9. Spécifications fonctionnelles détaillées

## 9.1 Authentification et gestion des comptes

- **Authentification centralisée** : les trois applications clientes utilisent le même service d'authentification de Supabase (adresse e-mail et mot de passe). Les deux espaces Web utilisent le même projet et le même flux d'authentification ; les mots de passe sont gérés exclusivement par Supabase Auth et la table Users ne contient aucun mot de passe.
- **Rôle** : chaque utilisateur possède un rôle unique (ADMIN, RESTAURANT_OWNER, CLIENT, DELIVERY) stocké dans la table Users, liée au compte d'authentification par l'identifiant.
- **ADMIN** : créé automatiquement par un script d'initialisation exécuté lors du déploiement de la plateforme.
- **RESTAURANT_OWNER** : créé par l'administrateur depuis l'espace Administration de l'application Web. La création du compte d'authentification est réalisée par une fonction serveur (Edge Function) disposant des droits nécessaires ; le compte est rattaché à un restaurant.
- **CLIENT** : s'inscrit lui-même ; son compte est immédiatement actif (ACTIVE).
- **DELIVERY** : s'inscrit lui-même ; son compte est créé avec le statut **PENDING**. Tant que l'administrateur ne l'a pas validé (statut ACTIVE), le livreur peut s'authentifier mais ne peut consulter aucune commande. Un compte SUSPENDED n'a plus accès à l'application.
- **Accès sans authentification** : seule l'application Client permet la consultation des restaurants et des menus sans authentification. L'authentification est exigée au moment de commander.

## 9.2 Cycle de vie d'une commande

Une commande suit les statuts autorisés ci-dessous. Toute transition non listée est refusée par la base de données.

| **Statut**             | **Signification**                                                  | **Transition vers**           | **Déclenchée par**                              |
| ---------------------- | ------------------------------------------------------------------ | ----------------------------- | ----------------------------------------------- |
| CREATED                | Commande créée par le client, en attente de réponse du restaurant. | ACCEPTED, REJECTED, CANCELLED | Restaurant (accepte / refuse) ; Client (annule) |
| ACCEPTED               | Commande acceptée par le restaurant.                               | AVAILABLE_FOR_DELIVERY        | Système (automatique)                           |
| AVAILABLE_FOR_DELIVERY | Commande visible par tous les livreurs dont le compte est actif.   | ASSIGNED                      | Livreur qui accepte                             |
| ASSIGNED               | Un livreur a accepté la commande.                                  | PICKED_UP                     | Livreur assigné                                 |
| PICKED_UP              | Le livreur a récupéré la commande au restaurant.                   | DELIVERED                     | Livreur assigné                                 |
| DELIVERED              | Commande livrée au client (statut final).                          | —                             | —                                               |
| REJECTED               | Commande refusée par le restaurant, avec motif (statut final).     | —                             | —                                               |
| CANCELLED              | Commande annulée par le client avant acceptation (statut final).   | —                             | —                                               |

**Précision :** le statut CANCELLED s'ajoute aux sept statuts initialement prévus afin de représenter l'annulation par le client, nécessaire à la fonctionnalité d'annulation d'une commande en attente. Lorsque le restaurant accepte une commande, la plateforme la publie automatiquement aux livreurs : la commande passe de ACCEPTED à AVAILABLE_FOR_DELIVERY dans la même opération.

## 9.3 Panier multi-restaurants et création des commandes

- Le panier est conservé sur l'appareil du client et peut contenir des plats de **plusieurs restaurants**.
- À la validation du panier, la plateforme crée **une commande distincte par restaurant**, chacune avec son propre cycle de statuts, ses frais de livraison et son éventuel livreur. Toutes les commandes sont créées dans une même transaction : soit elles sont toutes créées, soit aucune.
- Toutes les commandes issues d'une même validation sont livrées à **l'adresse choisie par le client**, dont la position (latitude, longitude) est sélectionnée sur la carte.
- Seuls les plats disponibles (is_available) d'un restaurant actif peuvent être commandés. Les prix unitaires sont figés dans OrderItems au moment de la commande.
- Le mode de paiement est unique : **paiement à la livraison (Cash On Delivery)**. Aucune donnée bancaire n'est collectée.

## 9.4 Calcul des montants et bénéfice de la plateforme

Chaque restaurant possède un **taux de commission** (commission_rate) et des **frais de livraison** (delivery_fee), paramétrés par l'administrateur. Les montants sont exprimés en dinars tunisiens (DT) avec trois décimales. Pour chaque commande :

| **Grandeur**                                        | **Formule**                                                      |
| --------------------------------------------------- | ---------------------------------------------------------------- |
| Montant d'une ligne                                 | `quantité × prix_unitaire`                                       |
| Commission d'une ligne (bénéfice par plat commandé) | `commission_amount = quantité × prix_unitaire × commission_rate` |
| Sous-total de la commande                           | `subtotal = Σ (quantité × prix_unitaire)`                        |
| Total à payer par le client                         | `total_price = subtotal + delivery_fee`                          |
| Bénéfice de la plateforme                           | `platform_profit = Σ commission_amount`                          |
| Montant revenant au restaurant                      | `subtotal − platform_profit`                                     |

**Exemple :** un restaurant dont le taux de commission est de 10 % (commission_rate = 0,100) et les frais de livraison de 3,000 DT reçoit une commande de 2 plats à 12,000 DT et d'une boisson à 3,000 DT. Le sous-total est de 27,000 DT, le total à payer de 30,000 DT et le bénéfice de la plateforme de 2,700 DT.

Les montants sont calculés par la base de données au moment de la création de la commande ; ils ne sont pas recalculés ultérieurement, ce qui protège l'historique contre les modifications de prix ou de taux. Le règlement financier entre la plateforme, les restaurants et les livreurs ne fait pas partie du périmètre du MVP.

## 9.5 Annulation par le client

Le client peut annuler une commande **uniquement lorsque son statut est CREATED** (en attente). Dès que le restaurant l'a acceptée (préparation) ou qu'elle est en cours de livraison, l'annulation est refusée par la base de données et le bouton d'annulation n'est plus proposé. L'annulation fait passer la commande au statut CANCELLED.

## 9.6 Refus par le restaurant

Le restaurateur peut refuser une commande au statut CREATED. La saisie d'un **motif de refus** est obligatoire ; il est enregistré dans le champ rejection_reason, la commande passe au statut REJECTED et le client en est informé, motif compris.

## 9.7 Affectation unique d'une commande à un livreur

Plusieurs livreurs voient simultanément les commandes disponibles ; il faut donc garantir qu'**une seule acceptation aboutisse**. L'acceptation est réalisée par une fonction de base de données qui effectue une mise à jour conditionnelle atomique : la commande n'est assignée que si elle est toujours au statut AVAILABLE_FOR_DELIVERY et sans livreur. Si une autre acceptation est intervenue entre-temps, la mise à jour ne modifie aucune ligne et le livreur reçoit un message indiquant que la commande a déjà été prise. Extrait indicatif :

```
create or replace function accept_delivery(p_order_id uuid)
returns orders language plpgsql security definer as $$
declare v_order orders;
begin
  if not exists (select 1 from users
      where id = auth.uid() and role = 'DELIVERY' and status = 'ACTIVE') then
    raise exception 'ACCESS_DENIED';
  end if;
```

```
  update orders
     set status = 'ASSIGNED', delivery_id = auth.uid(), updated_at = now()
   where id = p_order_id
     and status = 'AVAILABLE_FOR_DELIVERY'
     and delivery_id is null
  returning * into v_order;
```

```
  if not found then
    raise exception 'ORDER_ALREADY_TAKEN';
  end if;
  return v_order;
end; $$;
```

## 9.8 Cartes et suivi GPS

- **Sélection de la position** : la latitude et la longitude d'une adresse client (Addresses) et d'un restaurant (Restaurants) sont obtenues en plaçant un repère sur une carte ; elles ne sont jamais saisies manuellement. L'adresse textuelle est proposée par géocodage inverse.
- **Partage de la position du livreur** : pendant une livraison (statuts ASSIGNED et PICKED_UP), l'application Livreur transmet périodiquement sa position GPS, enregistrée dans les champs driver_latitude, driver_longitude et driver_location_updated_at de la commande.
- **Suivi côté client** : l'application Client s'abonne aux modifications de la commande grâce au service temps réel de Supabase et déplace le repère du livreur sur la carte, avec le restaurant et l'adresse de livraison.
- **Côté livreur** : la carte affiche le restaurant, l'adresse du client et sa propre position.
- **Permissions** : la localisation n'est demandée au livreur qu'avec son consentement explicite et uniquement pendant une livraison en cours.

## 9.9 Notifications push

Les notifications sont envoyées par une fonction serveur (Edge Function) déclenchée par les changements de statut des commandes, via Firebase Cloud Messaging. Le jeton de l'appareil (fcm_token) est enregistré dans la table Users lors de la connexion.

| **Événement**            | **Destinataire** | **Message**                                        |
| ------------------------ | ---------------- | -------------------------------------------------- |
| Commande créée           | Client           | Confirmation de la création de la commande.        |
| CREATED → ACCEPTED       | Client           | Le restaurant a accepté la commande.               |
| CREATED → REJECTED       | Client           | Le restaurant a refusé la commande, avec le motif. |
| → AVAILABLE_FOR_DELIVERY | Livreurs actifs  | Une nouvelle commande est disponible.              |
| → ASSIGNED               | Client           | Un livreur a pris en charge la commande.           |
| → PICKED_UP              | Client           | Le livreur a récupéré la commande.                 |
| → DELIVERED              | Client           | La commande a été livrée.                          |

Le restaurateur, utilisant une application web, est averti des nouvelles commandes par une mise à jour en temps réel de sa liste de commandes accompagnée d'une alerte visuelle dans l'application.

## 9.10 Gestion des images

Les images du logo, de la couverture et des plats sont téléversées depuis l'espace Restaurant de l'application Web unique vers le service de stockage de fichiers de Supabase. Seule l'URL de l'image est enregistrée dans la base (logo_url, cover_url, image_url). Les formats acceptés sont JPEG et PNG ; la taille maximale par image est de 2 Mo. Un restaurateur ne peut écrire que dans l'espace de stockage de son propre restaurant.

## 9.11 Règles de gestion récapitulatives

| **ID** | **Règle de gestion**                                                                                                   |
| ------ | ---------------------------------------------------------------------------------------------------------------------- |
| RG-01  | Un utilisateur possède un seul rôle.                                                                                   |
| RG-02  | Un client non authentifié ne peut que consulter les restaurants et les menus.                                          |
| RG-03  | Un compte livreur est créé au statut PENDING et ne donne accès aux commandes qu'après validation par l'administrateur. |
| RG-04  | Un compte restaurateur ne peut être créé que par l'administrateur.                                                     |
| RG-05  | Un panier peut contenir des plats de plusieurs restaurants ; une commande est créée par restaurant.                    |
| RG-06  | Le paiement s'effectue exclusivement à la livraison.                                                                   |
| RG-07  | Le total d'une commande est égal au sous-total des plats augmenté des frais de livraison du restaurant.                |
| RG-08  | Le bénéfice de la plateforme est la somme des commissions calculées sur chaque plat commandé.                          |
| RG-09  | Le client ne peut annuler une commande qu'au statut CREATED.                                                           |
| RG-10  | Le refus d'une commande par le restaurant exige un motif.                                                              |
| RG-11  | Une commande ne peut être assignée qu'à un seul livreur.                                                               |
| RG-12  | Seul le livreur assigné peut mettre à jour le statut de sa livraison.                                                  |
| RG-13  | Un restaurateur n'accède qu'aux données et aux commandes de son restaurant.                                            |
| RG-14  | Les statuts DELIVERED, REJECTED et CANCELLED sont des statuts finaux.                                                  |

# 10. Cas d'utilisation

## 10.1 Liste des cas d'utilisation

| **ID** | **Cas d'utilisation**                       | **Acteur(s)**                   |
| ------ | ------------------------------------------- | ------------------------------- |
| UC-01  | S'inscrire                                  | Client, Livreur                 |
| UC-02  | S'authentifier                              | Tous les acteurs                |
| UC-03  | Consulter et rechercher des restaurants     | Client (avec ou sans connexion) |
| UC-04  | Consulter le menu d'un restaurant           | Client (avec ou sans connexion) |
| UC-05  | Gérer le panier                             | Client                          |
| UC-06  | Passer une commande                         | Client                          |
| UC-07  | Choisir l'adresse de livraison sur la carte | Client                          |
| UC-08  | Annuler une commande en attente             | Client                          |
| UC-09  | Suivre une commande (statut et carte)       | Client                          |
| UC-10  | Consulter l'historique des commandes        | Client                          |
| UC-11  | Gérer le profil                             | Client                          |
| UC-12  | Gérer les informations du restaurant        | Restaurateur                    |
| UC-13  | Gérer les catégories                        | Restaurateur                    |
| UC-14  | Gérer les plats                             | Restaurateur                    |
| UC-15  | Accepter ou refuser une commande            | Restaurateur                    |
| UC-16  | Consulter les commandes disponibles         | Livreur                         |
| UC-17  | Accepter une commande                       | Livreur                         |
| UC-18  | Mettre à jour le statut de livraison        | Livreur                         |
| UC-19  | Partager sa position GPS                    | Livreur                         |
| UC-20  | Consulter le tableau de bord                | Administrateur                  |
| UC-21  | Gérer les utilisateurs                      | Administrateur                  |
| UC-22  | Gérer les restaurants                       | Administrateur                  |
| UC-23  | Créer un compte restaurateur                | Administrateur                  |
| UC-24  | Valider un compte livreur                   | Administrateur                  |
| UC-25  | Consulter toutes les commandes              | Administrateur                  |

Le diagramme de cas d'utilisation global est proposé en section 12 (code PlantUML en annexe A, diagramme D1).

## 10.2 Description détaillée des cas d'utilisation principaux

### UC-01 – S'inscrire (livreur)

| **Acteur(s)**             | Livreur                                                                                                                                                                                                                                                                                                                      |
| ------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Préconditions**         | Le livreur dispose de l'application Android Livreur et d'une adresse e-mail non encore utilisée.                                                                                                                                                                                                                             |
| **Scénario nominal**      | 1\. Le livreur ouvre l'écran d'inscription.<br><br>2\. Il saisit nom, prénom, e-mail, téléphone et mot de passe.<br><br>3\. Le système crée le compte d'authentification et l'enregistrement Users avec le rôle DELIVERY et le statut PENDING.<br><br>4\. L'application affiche l'écran « Compte en attente de validation ». |
| **Scénarios alternatifs** | A1 : e-mail déjà utilisé → message d'erreur.<br><br>A2 : champs invalides → message de validation.                                                                                                                                                                                                                           |
| **Postconditions**        | Le compte existe avec le statut PENDING ; aucune commande n'est accessible.                                                                                                                                                                                                                                                  |

### UC-06 – Passer une commande

| **Acteur(s)**             | Client                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Préconditions**         | Le panier contient au moins un plat ; le client est authentifié ; tous les plats sont disponibles.                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Scénario nominal**      | 1\. Le client ouvre son panier, regroupé par restaurant.<br><br>2\. Il choisit ou ajoute une adresse de livraison sur la carte (UC-07).<br><br>3\. Il vérifie le récapitulatif : sous-total, frais de livraison et total par restaurant, paiement à la livraison.<br><br>4\. Il confirme la commande.<br><br>5\. Le système crée une commande CREATED par restaurant, calcule les montants et enregistre les lignes.<br><br>6\. Le restaurant est informé en temps réel et le client reçoit une confirmation. |
| **Scénarios alternatifs** | A1 : client non authentifié → redirection vers l'authentification (UC-02), le panier est conservé.<br><br>A2 : un plat devenu indisponible ou un restaurant désactivé → la validation est refusée et le client est invité à modifier son panier.                                                                                                                                                                                                                                                              |
| **Postconditions**        | Une commande au statut CREATED existe pour chaque restaurant du panier ; le panier est vidé.                                                                                                                                                                                                                                                                                                                                                                                                                  |

### UC-08 – Annuler une commande en attente

| **Acteur(s)**             | Client                                                                                                                                                                |
| ------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Préconditions**         | Le client est authentifié ; la commande lui appartient et est au statut CREATED.                                                                                      |
| **Scénario nominal**      | 1\. Le client ouvre le détail de la commande.<br><br>2\. Il choisit « Annuler la commande » et confirme.<br><br>3\. Le système passe la commande au statut CANCELLED. |
| **Scénarios alternatifs** | A1 : la commande a été acceptée entre-temps → l'annulation est refusée et le statut actuel est affiché.                                                               |
| **Postconditions**        | La commande est au statut CANCELLED (statut final).                                                                                                                   |

### UC-15 – Accepter ou refuser une commande

| **Acteur(s)**             | Restaurateur                                                                                                                                                                                                                                                                           |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Préconditions**         | Le restaurateur est authentifié ; une commande de son restaurant est au statut CREATED.                                                                                                                                                                                                |
| **Scénario nominal**      | 1\. Le restaurateur est alerté de l'arrivée d'une commande.<br><br>2\. Il consulte le détail (plats, quantités, total).<br><br>3\. Il clique sur « Accepter ».<br><br>4\. Le système passe la commande à ACCEPTED puis à AVAILABLE_FOR_DELIVERY, et notifie le client et les livreurs. |
| **Scénarios alternatifs** | A1 : refus → le restaurateur saisit un motif obligatoire ; la commande passe à REJECTED et le client est notifié.<br><br>A2 : la commande a été annulée par le client entre-temps → l'action est refusée.                                                                              |
| **Postconditions**        | La commande est acceptée et visible par les livreurs, ou refusée avec motif.                                                                                                                                                                                                           |

### UC-17 – Accepter une commande

| **Acteur(s)**             | Livreur                                                                                                                                                                                                                                                                                                                     |
| ------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Préconditions**         | Le livreur est authentifié avec un compte ACTIVE ; la commande est au statut AVAILABLE_FOR_DELIVERY.                                                                                                                                                                                                                        |
| **Scénario nominal**      | 1\. Le livreur consulte la liste des commandes disponibles (UC-16).<br><br>2\. Il ouvre le détail d'une commande.<br><br>3\. Il clique sur « Accepter ».<br><br>4\. Le système exécute l'affectation atomique : la commande passe à ASSIGNED et son identifiant de livreur est renseigné.<br><br>5\. Le client est notifié. |
| **Scénarios alternatifs** | A1 : un autre livreur a accepté la commande au même instant → message « commande déjà prise » et retour à la liste.                                                                                                                                                                                                         |
| **Postconditions**        | La commande est assignée à un seul livreur.                                                                                                                                                                                                                                                                                 |

### UC-18 – Mettre à jour le statut de livraison

| **Acteur(s)**             | Livreur                                                                                                                                                                                                                                                                                                                        |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Préconditions**         | La commande est assignée au livreur authentifié.                                                                                                                                                                                                                                                                               |
| **Scénario nominal**      | 1\. Le livreur arrive au restaurant et clique sur « Commande récupérée » : statut PICKED_UP.<br><br>2\. Pendant le trajet, sa position est partagée (UC-19) et visible par le client.<br><br>3\. À la remise au client, il clique sur « Commande livrée » : statut DELIVERED.<br><br>4\. Le client est notifié à chaque étape. |
| **Scénarios alternatifs** | A1 : perte de connexion → la mise à jour est rejouée au retour du réseau.                                                                                                                                                                                                                                                      |
| **Postconditions**        | La commande est au statut DELIVERED (statut final) ; le partage de position s'arrête.                                                                                                                                                                                                                                          |

### UC-23 – Créer un compte restaurateur

| **Acteur(s)**             | Administrateur                                                                                                                                                                                                                                                                                                                                                                       |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Préconditions**         | L'administrateur est authentifié ; un restaurant a contacté l'administrateur pour rejoindre la plateforme.                                                                                                                                                                                                                                                                           |
| **Scénario nominal**      | 1\. L'administrateur ouvre le formulaire de création de restaurateur.<br><br>2\. Il saisit l'identité et l'e-mail du restaurateur, un mot de passe initial et les informations du restaurant.<br><br>3\. Le système crée, via une fonction serveur sécurisée, le compte d'authentification, l'enregistrement Users (rôle RESTAURANT_OWNER, statut ACTIVE) et le restaurant rattaché. |
| **Scénarios alternatifs** | A1 : e-mail déjà utilisé → erreur.                                                                                                                                                                                                                                                                                                                                                   |
| **Postconditions**        | Le restaurateur peut se connecter à l'espace Restaurant de l'application Web unique.                                                                                                                                                                                                                                                                                                |

### UC-24 – Valider un compte livreur

| **Acteur(s)**             | Administrateur                                                                                                                                                                      |
| ------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Préconditions**         | L'administrateur est authentifié ; au moins un compte livreur est au statut PENDING.                                                                                                |
| **Scénario nominal**      | 1\. L'administrateur ouvre la liste des livreurs en attente.<br><br>2\. Il consulte les informations d'un livreur.<br><br>3\. Il clique sur « Valider » : le statut passe à ACTIVE. |
| **Scénarios alternatifs** | A1 : refus → le statut passe à SUSPENDED et le livreur n'a pas accès aux commandes.                                                                                                 |
| **Postconditions**        | Le livreur validé peut consulter et accepter des commandes.                                                                                                                         |

# 11. User Stories

Les user stories suivent le format « En tant que… je veux… afin de… ». Elles sont organisées par rôle et sont reliées aux besoins fonctionnels de la section 7.

### 11.1 Client

| **ID** | **En tant que…** | **Je veux…**                                                           | **Afin de…**                           | **Besoin**  |
| ------ | ---------------- | ---------------------------------------------------------------------- | -------------------------------------- | ----------- |
| US-01  | Visiteur         | consulter et rechercher les restaurants sans me connecter              | découvrir l'offre avant de m'inscrire  | BF-C01, C02 |
| US-02  | Visiteur         | consulter le menu et les détails d'un restaurant                       | choisir ce que je souhaite commander   | BF-C03, C04 |
| US-03  | Visiteur         | créer un compte puis me connecter                                      | pouvoir passer commande                | BF-C05, C06 |
| US-04  | Client           | gérer mon profil et mes adresses                                       | commander plus rapidement              | BF-C07, C08 |
| US-05  | Client           | choisir mon adresse sur une carte                                      | être livré précisément                 | BF-C08      |
| US-06  | Client           | ajouter à mon panier des plats de plusieurs restaurants                | commander en une seule validation      | BF-C09      |
| US-07  | Client           | passer commande et payer à la livraison                                | ne pas avoir à payer en ligne          | BF-C10      |
| US-08  | Client           | annuler ma commande tant qu'elle est en attente                        | corriger une erreur de commande        | BF-C11      |
| US-09  | Client           | consulter l'historique de mes commandes                                | retrouver mes commandes passées        | BF-C12      |
| US-10  | Client           | suivre le statut de ma commande et la position du livreur sur la carte | savoir quand je serai livré            | BF-C13      |
| US-11  | Client           | recevoir des notifications à chaque étape                              | être informé sans ouvrir l'application | BF-C14      |

### 11.2 Restaurateur

| **ID** | **En tant que…** | **Je veux…**                                                            | **Afin de…**                             | **Besoin**  |
| ------ | ---------------- | ----------------------------------------------------------------------- | ---------------------------------------- | ----------- |
| US-12  | Restaurateur     | me connecter à mon espace                                               | gérer mon restaurant en sécurité         | BF-R01      |
| US-13  | Restaurateur     | modifier les informations de mon restaurant et sa position sur la carte | présenter mon établissement aux clients  | BF-R02      |
| US-14  | Restaurateur     | gérer mes catégories                                                    | organiser mon menu                       | BF-R03      |
| US-15  | Restaurateur     | gérer mes plats avec leurs images                                       | proposer un menu attractif et à jour     | BF-R04, R05 |
| US-16  | Restaurateur     | voir les nouvelles commandes en temps réel                              | les traiter rapidement                   | BF-R06, R09 |
| US-17  | Restaurateur     | accepter une commande                                                   | lancer sa préparation et sa livraison    | BF-R07      |
| US-18  | Restaurateur     | refuser une commande en indiquant un motif                              | informer le client de la raison du refus | BF-R08      |

### 11.3 Livreur

| **ID** | **En tant que…** | **Je veux…**                                                      | **Afin de…**                                 | **Besoin**    |
| ------ | ---------------- | ----------------------------------------------------------------- | -------------------------------------------- | ------------- |
| US-19  | Livreur          | créer un compte et attendre sa validation                         | rejoindre la plateforme après contrôle       | BF-L01        |
| US-20  | Livreur          | me connecter à l'application                                      | accéder à mes livraisons                     | BF-L02        |
| US-21  | Livreur          | consulter les commandes disponibles                               | choisir une livraison                        | BF-L03        |
| US-22  | Livreur          | accepter une commande sans conflit avec un autre livreur          | être sûr d'être le seul livreur affecté      | BF-L04, BF-06 |
| US-23  | Livreur          | consulter les détails d'une livraison et voir la carte            | trouver le restaurant et l'adresse du client | BF-L05, L07   |
| US-24  | Livreur          | mettre à jour le statut (assignée, récupérée, livrée)             | tenir le client informé                      | BF-L06        |
| US-25  | Livreur          | recevoir une notification lors d'une nouvelle commande disponible | ne pas manquer d'opportunité de livraison    | BF-L08        |

### 11.4 Administrateur

| **ID** | **En tant que…** | **Je veux…**                                                            | **Afin de…**                               | **Besoin** |
| ------ | ---------------- | ----------------------------------------------------------------------- | ------------------------------------------ | ---------- |
| US-26  | Administrateur   | consulter un tableau de bord                                            | avoir une vue d'ensemble de la plateforme  | BF-A01     |
| US-27  | Administrateur   | gérer les utilisateurs (suspension, réactivation)                       | contrôler l'accès à la plateforme          | BF-A02     |
| US-28  | Administrateur   | gérer les restaurants                                                   | maîtriser les établissements présents      | BF-A03     |
| US-29  | Administrateur   | créer des comptes restaurateurs                                         | intégrer les restaurants qui me contactent | BF-A04     |
| US-30  | Administrateur   | valider ou refuser les comptes livreurs                                 | contrôler les personnes qui livrent        | BF-A05     |
| US-31  | Administrateur   | consulter toutes les commandes                                          | superviser l'activité                      | BF-A06     |
| US-32  | Administrateur   | paramétrer la commission et les frais de livraison de chaque restaurant | piloter le modèle économique               | BF-A07     |

# 12. Diagrammes UML à proposer

Sept diagrammes UML sont proposés pour modéliser le système. Leur code PlantUML complet figure en **annexe A** ; il peut être rendu en image avec n'importe quel outil compatible PlantUML (extension d'éditeur, serveur en ligne ou ligne de commande) et inséré dans le rapport final.

| **Réf.** | **Diagramme**                            | **Type UML**      | **Description textuelle**                                                                                                                                                                                                                                                                                                                                    |
| -------- | ---------------------------------------- | ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| D1       | Cas d'utilisation global                 | Cas d'utilisation | Quatre acteurs (Client, Restaurateur, Livreur, Administrateur) et les 25 cas d'utilisation de la plateforme. L'authentification est reliée par une relation « include » à tous les cas qui l'exigent ; le choix de l'adresse sur la carte est inclus dans la passation de commande et le partage de position GPS dans la mise à jour du statut de livraison. |
| D2       | Diagramme de classes (modèle de données) | Classes           | Sept entités (Users, Addresses, Restaurants, Categories, MenuItems, Orders, OrderItems) et trois énumérations (Role, UserStatus, OrderStatus). Une commande appartient à un client et à un restaurant, est livrée par au plus un livreur à une adresse, et se compose d'au moins une ligne.                                                                  |
| D3       | États d'une commande                     | États-transitions | Les huit statuts d'une commande, les transitions autorisées et l'acteur qui les déclenche. Les statuts DELIVERED, REJECTED et CANCELLED sont finaux.                                                                                                                                                                                                         |
| D4       | Passation d'une commande                 | Séquence          | Échanges entre le client, l'application Android, l'API Supabase, la base PostgreSQL, la fonction de notification, Firebase Cloud Messaging et l'espace Restaurant de l'application Web unique, de la validation du panier à l'affichage du suivi.                                                                                                              |
| D5       | Acceptation concurrente d'une commande   | Séquence          | Deux livreurs acceptant la même commande au même instant : la mise à jour conditionnelle atomique en retient un seul et renvoie une erreur à l'autre.                                                                                                                                                                                                        |
| D6       | Architecture générale                    | Composants        | L'application Web unique et ses deux espaces par rôle, les deux applications Android, les services Supabase (authentification, API, temps réel, stockage, fonctions serveur, PostgreSQL) et les services externes (Firebase Cloud Messaging, Google Maps Platform).                                     |
| D7       | Inscription et validation d'un livreur   | Activité          | Parcours du livreur depuis la création du compte (statut PENDING) jusqu'à l'accès aux commandes, avec la décision de l'administrateur (valider ou refuser).                                                                                                                                                                                                  |

# 13. Architecture générale du système

## 13.1 Vue d'ensemble

La plateforme adopte une architecture **client – Backend-as-a-Service** : trois applications clientes — un projet Web React unique avec deux espaces par rôle et deux applications Android — communiquent avec Supabase, qui fournit l'authentification, la base de données PostgreSQL, le temps réel, le stockage de fichiers et les fonctions serveur. Les règles métier critiques sont portées par la base de données (contraintes, politiques de sécurité au niveau des lignes, fonctions et déclencheurs), ce qui garantit leur application identique quelle que soit l'application appelante. Le diagramme de composants D6 (annexe A) illustre cette architecture.

## 13.2 Composants

| **Composant**                  | **Technologie**                                                                        | **Rôle**                                                           |
| ------------------------------ | -------------------------------------------------------------------------------------- | ------------------------------------------------------------------ |
| Application Web unique         | React, Tailwind CSS, client JavaScript Supabase                                        | Espaces Administration (ADMIN) et Restaurant (RESTAURANT_OWNER).   |
| Application Android Client     | Kotlin, Jetpack Compose, client Kotlin Supabase, Google Maps, Firebase Cloud Messaging | Consultation, commande et suivi par le client.                     |
| Application Android Livreur    | Kotlin, Jetpack Compose, client Kotlin Supabase, Google Maps, Firebase Cloud Messaging | Prise en charge et suivi des livraisons.                           |
| Supabase Auth                  | Service d'authentification (jetons JWT)                                                | Authentification centralisée des quatre rôles.                     |
| Supabase API (REST / RPC)      | API générée à partir du schéma PostgreSQL                                              | Accès aux données et appel des fonctions métier.                   |
| Supabase Realtime              | Diffusion des changements de la base                                                   | Nouvelles commandes, changements de statut, position du livreur.   |
| Supabase Storage               | Stockage de fichiers                                                                   | Images des logos, couvertures et plats.                            |
| Supabase Edge Functions        | Fonctions serveur                                                                      | Création des comptes restaurateurs ; envoi des notifications push. |
| PostgreSQL                     | Base de données relationnelle                                                          | Stockage unique partagé par les trois applications clientes.       |
| Firebase Cloud Messaging       | Service de notifications                                                               | Acheminement des notifications push vers Android.                  |
| Google Maps Platform           | Cartes et géocodage                                                                    | Affichage des cartes, sélection des positions, adresse proposée.   |

## 13.3 Architecture interne des applications

- **Application Web** : une application monopage React organisée en espaces fonctionnels et protégés par rôle (Administration et Restaurant), avec routage côté client, composants réutilisables stylés avec Tailwind CSS et un seul projet Web connecté au projet Supabase.
- **Applications Android** : architecture MVVM (interfaces Jetpack Compose, ViewModel, couche de données), navigation Compose, coroutines Kotlin pour les appels réseau et abonnement au temps réel pour le suivi des commandes.
- **Séparation des responsabilités** : les applications n'exécutent que la présentation et les appels ; les calculs de montants, la validation des transitions de statut et l'affectation d'un livreur sont réalisés dans la base de données.

## 13.4 Flux principaux

- **Commande** : le client valide son panier ; une fonction de base de données crée les commandes et calcule les montants ; le restaurant est informé par le temps réel et le client par notification (diagramme D4).
- **Acceptation par le restaurant** : la commande passe à ACCEPTED puis est publiée automatiquement aux livreurs actifs, qui sont notifiés.
- **Affectation** : le livreur accepte via la fonction d'affectation atomique (diagramme D5), puis met à jour le statut pendant que sa position est diffusée au client.

## 13.5 Déploiement

Le MVP repose sur un projet Supabase unique (base de données, authentification, stockage, fonctions). L'application Web unique est produite sous forme de fichiers statiques déployables sur un hébergeur statique ; les deux applications Android sont distribuées sous forme de fichiers APK installés sur les appareils de démonstration. Le schéma de base de données est versionné par scripts de migration SQL.

# 14. Architecture de la base de données

## 14.1 Principes

- Base **PostgreSQL** gérée par Supabase, **partagée** par les trois applications clientes.
- Identifiants de type **uuid** ; noms de tables et colonnes en minuscules avec séparateur « _ » dans l'implémentation.
- Montants en **numeric(10,3)** (dinar tunisien, trois décimales) ; positions en **double precision** ; dates en **timestamptz**.
- Le modèle conserve les sept tables du besoin initial ; seules quelques colonnes simples y sont ajoutées (colonne « Origine » = Ajout), sans nouvelle table.
- La table Users est liée au service d'authentification par son identifiant et **ne contient pas de mot de passe**, celui-ci étant géré par Supabase Auth.
- Le diagramme de classes D2 (annexe A) représente ce modèle.

## 14.2 Types énumérés

| **Type**     | **Valeurs**                                                                                    |
| ------------ | ---------------------------------------------------------------------------------------------- |
| user_role    | ADMIN, RESTAURANT_OWNER, CLIENT, DELIVERY                                                      |
| user_status  | PENDING, ACTIVE, SUSPENDED                                                                     |
| order_status | CREATED, ACCEPTED, AVAILABLE_FOR_DELIVERY, ASSIGNED, PICKED_UP, DELIVERED, REJECTED, CANCELLED |

## 14.3 Description des tables

### Table Users

| **Colonne** | **Type**    | **Contraintes**          | **Description**                                             | **Origine** |
| ----------- | ----------- | ------------------------ | ----------------------------------------------------------- | ----------- |
| id          | uuid        | PK, FK → auth.users(id)  | Identifiant de l'utilisateur.                               | Initial     |
| nom         | text        | NOT NULL                 | Nom.                                                        | Initial     |
| prenom      | text        | NOT NULL                 | Prénom.                                                     | Initial     |
| email       | text        | UNIQUE, NOT NULL         | Adresse e-mail.                                             | Initial     |
| telephone   | text        | —                        | Numéro de téléphone.                                        | Initial     |
| role        | user_role   | NOT NULL                 | Rôle de l'utilisateur.                                      | Initial     |
| created_at  | timestamptz | DEFAULT now()            | Date de création.                                           | Initial     |
| status      | user_status | NOT NULL, DEFAULT ACTIVE | Statut du compte (PENDING pour un livreur à l'inscription). | Ajout       |
| fcm_token   | text        | NULL                     | Jeton de l'appareil pour les notifications push.            | Ajout       |

### Table Addresses

| **Colonne** | **Type**         | **Contraintes**          | **Description**                                   | **Origine** |
| ----------- | ---------------- | ------------------------ | ------------------------------------------------- | ----------- |
| id          | uuid             | PK                       | Identifiant.                                      | Initial     |
| user_id     | uuid             | FK → Users(id), NOT NULL | Propriétaire de l'adresse.                        | Initial     |
| label       | text             | NOT NULL                 | Libellé (Maison, Travail…).                       | Initial     |
| adresse     | text             | NOT NULL                 | Adresse textuelle proposée par géocodage inverse. | Initial     |
| latitude    | double precision | NOT NULL                 | Latitude issue de la carte.                       | Initial     |
| longitude   | double precision | NOT NULL                 | Longitude issue de la carte.                      | Initial     |

### Table Restaurants

| **Colonne**     | **Type**         | **Contraintes**          | **Description**                                 | **Origine** |
| --------------- | ---------------- | ------------------------ | ----------------------------------------------- | ----------- |
| id              | uuid             | PK                       | Identifiant.                                    | Initial     |
| nom             | text             | NOT NULL                 | Nom du restaurant.                              | Initial     |
| description     | text             | —                        | Description.                                    | Initial     |
| adresse         | text             | NOT NULL                 | Adresse textuelle.                              | Initial     |
| logo_url        | text             | —                        | URL du logo.                                    | Initial     |
| cover_url       | text             | —                        | URL de l'image de couverture.                   | Initial     |
| owner_id        | uuid             | FK → Users(id), NOT NULL | Restaurateur propriétaire.                      | Initial     |
| latitude        | double precision | NOT NULL                 | Latitude issue de la carte.                     | Ajout       |
| longitude       | double precision | NOT NULL                 | Longitude issue de la carte.                    | Ajout       |
| commission_rate | numeric(4,3)     | CHECK entre 0 et 1       | Taux de commission (0,100 = 10 %).              | Ajout       |
| delivery_fee    | numeric(10,3)    | CHECK ≥ 0                | Frais de livraison des commandes du restaurant. | Ajout       |
| is_active       | boolean          | DEFAULT true             | Restaurant visible et commandable.              | Ajout       |

### Table Categories

| **Colonne**   | **Type** | **Contraintes**                         | **Description**                          | **Origine** |
| ------------- | -------- | --------------------------------------- | ---------------------------------------- | ----------- |
| id            | uuid     | PK                                      | Identifiant.                             | Initial     |
| restaurant_id | uuid     | FK → Restaurants(id), ON DELETE CASCADE | Restaurant propriétaire de la catégorie. | Initial     |
| nom           | text     | NOT NULL                                | Nom de la catégorie.                     | Initial     |

### Table MenuItems

| **Colonne**  | **Type**      | **Contraintes**                        | **Description**          | **Origine** |
| ------------ | ------------- | -------------------------------------- | ------------------------ | ----------- |
| id           | uuid          | PK                                     | Identifiant.             | Initial     |
| category_id  | uuid          | FK → Categories(id), ON DELETE CASCADE | Catégorie du plat.       | Initial     |
| nom          | text          | NOT NULL                               | Nom du plat.             | Initial     |
| description  | text          | —                                      | Description du plat.     | Initial     |
| prix         | numeric(10,3) | CHECK ≥ 0                              | Prix du plat.            | Initial     |
| image_url    | text          | —                                      | URL de l'image du plat.  | Initial     |
| is_available | boolean       | DEFAULT true                           | Plat commandable ou non. | Ajout       |

### Table Orders

| **Colonne**                | **Type**         | **Contraintes**                  | **Description**                                  | **Origine** |
| -------------------------- | ---------------- | -------------------------------- | ------------------------------------------------ | ----------- |
| id                         | uuid             | PK                               | Identifiant.                                     | Initial     |
| client_id                  | uuid             | FK → Users(id), NOT NULL         | Client qui a passé la commande.                  | Initial     |
| restaurant_id              | uuid             | FK → Restaurants(id), NOT NULL   | Restaurant concerné.                             | Initial     |
| delivery_id                | uuid             | FK → Users(id), NULL             | Livreur assigné (NULL tant que non assignée).    | Initial     |
| address_id                 | uuid             | FK → Addresses(id), NOT NULL     | Adresse de livraison.                            | Initial     |
| status                     | order_status     | NOT NULL, DEFAULT CREATED        | Statut de la commande.                           | Initial     |
| total_price                | numeric(10,3)    | NOT NULL                         | Total à payer (sous-total + frais de livraison). | Initial     |
| created_at                 | timestamptz      | DEFAULT now()                    | Date de création.                                | Initial     |
| subtotal                   | numeric(10,3)    | NOT NULL                         | Somme des lignes de la commande.                 | Ajout       |
| delivery_fee               | numeric(10,3)    | NOT NULL                         | Frais de livraison appliqués.                    | Ajout       |
| platform_profit            | numeric(10,3)    | NOT NULL                         | Bénéfice de la plateforme sur la commande.       | Ajout       |
| rejection_reason           | text             | Obligatoire si status = REJECTED | Motif de refus par le restaurant.                | Ajout       |
| driver_latitude            | double precision | NULL                             | Dernière latitude du livreur.                    | Ajout       |
| driver_longitude           | double precision | NULL                             | Dernière longitude du livreur.                   | Ajout       |
| driver_location_updated_at | timestamptz      | NULL                             | Horodatage de la dernière position.              | Ajout       |
| updated_at                 | timestamptz      | DEFAULT now()                    | Date de dernière modification.                   | Ajout       |

### Table OrderItems

| **Colonne**       | **Type**      | **Contraintes**                    | **Description**                              | **Origine** |
| ----------------- | ------------- | ---------------------------------- | -------------------------------------------- | ----------- |
| id                | uuid          | PK                                 | Identifiant.                                 | Initial     |
| order_id          | uuid          | FK → Orders(id), ON DELETE CASCADE | Commande concernée.                          | Initial     |
| menu_item_id      | uuid          | FK → MenuItems(id), NOT NULL       | Plat commandé.                               | Initial     |
| quantite          | integer       | CHECK > 0                          | Quantité commandée.                          | Initial     |
| prix_unitaire     | numeric(10,3) | NOT NULL                           | Prix unitaire figé au moment de la commande. | Initial     |
| commission_amount | numeric(10,3) | NOT NULL                           | Commission de la plateforme sur la ligne.    | Ajout       |

## 14.4 Relations entre les tables

| **Relation**             | **Cardinalité** | **Règle**                                                                 |
| ------------------------ | --------------- | ------------------------------------------------------------------------- |
| Users → Addresses        | 1 – 0..\*       | Un utilisateur possède plusieurs adresses.                                |
| Users → Restaurants      | 1 – 0..\*       | Un restaurateur est propriétaire de son restaurant (owner_id).            |
| Restaurants → Categories | 1 – 0..\*       | Un restaurant contient plusieurs catégories (suppression en cascade).     |
| Categories → MenuItems   | 1 – 0..\*       | Une catégorie regroupe plusieurs plats (suppression en cascade).          |
| Users → Orders (client)  | 1 – 0..\*       | Un client passe plusieurs commandes.                                      |
| Users → Orders (livreur) | 0..1 – 0..\*    | Un livreur livre plusieurs commandes ; une commande a au plus un livreur. |
| Restaurants → Orders     | 1 – 0..\*       | Un restaurant reçoit plusieurs commandes.                                 |
| Addresses → Orders       | 1 – 0..\*       | Une adresse peut servir à plusieurs commandes.                            |
| Orders → OrderItems      | 1 – 1..\*       | Une commande comporte au moins une ligne (suppression en cascade).        |
| MenuItems → OrderItems   | 1 – 0..\*       | Un plat commandé ne peut pas être supprimé ; il est rendu indisponible.   |

## 14.5 Sécurité au niveau des lignes (RLS)

La sécurité des données est assurée par les politiques de sécurité au niveau des lignes (Row Level Security) de PostgreSQL, activées sur toutes les tables.

| **Table**             | **Lecture**                                                                                                                                                                                                | **Écriture**                                                                                                                                     |
| --------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------ |
| Users                 | Chaque utilisateur lit son profil ; l'administrateur lit tous les profils ; le livreur lit le nom et le téléphone du client des commandes qui lui sont assignées (vue restreinte).                         | Chaque utilisateur modifie son profil (hors rôle et statut) ; l'administrateur modifie le statut ; création via inscription ou fonction serveur. |
| Addresses             | Le propriétaire ; le livreur assigné à la commande concernée ; l'administrateur.                                                                                                                           | Le propriétaire uniquement.                                                                                                                      |
| Restaurants           | Tous (visiteurs inclus) pour les restaurants actifs ; propriétaire et administrateur pour tous.                                                                                                            | Le propriétaire modifie les informations de son restaurant ; l'administrateur modifie tout, y compris commission, frais et activation.           |
| Categories, MenuItems | Tous pour les restaurants actifs ; propriétaire et administrateur pour tous.                                                                                                                               | Le propriétaire de son restaurant ; l'administrateur.                                                                                            |
| Orders                | Le client pour ses commandes ; le restaurateur pour celles de son restaurant ; le livreur actif pour les commandes AVAILABLE_FOR_DELIVERY et celles qui lui sont assignées ; l'administrateur pour toutes. | Aucune écriture directe : toutes les modifications passent par des fonctions qui contrôlent le rôle et la transition de statut.                  |
| OrderItems            | Mêmes règles que la commande parente.                                                                                                                                                                      | Création uniquement par la fonction de création de commandes.                                                                                    |

## 14.6 Fonctions, déclencheurs et index

| **Élément**                                  | **Rôle**                                                                                                                                                   |
| -------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `create_orders(adresse, lignes)`             | Crée une commande par restaurant, calcule sous-total, frais, total, commissions et bénéfice, dans une transaction.                                         |
| `cancel_order(order_id)`                     | Passe la commande à CANCELLED si elle appartient au client et est au statut CREATED.                                                                       |
| `restaurant_accept_order(order_id)`          | Passe la commande à ACCEPTED puis à AVAILABLE_FOR_DELIVERY ; réservé au restaurateur concerné.                                                             |
| `restaurant_reject_order(order_id, motif)`   | Passe la commande à REJECTED avec motif obligatoire ; réservé au restaurateur concerné.                                                                    |
| `accept_delivery(order_id)`                  | Affectation atomique d'une commande à un livreur actif (voir section 9.7).                                                                                 |
| `update_delivery_status(order_id, statut)`   | Passe de ASSIGNED à PICKED_UP, puis à DELIVERED ; réservé au livreur assigné.                                                                              |
| `update_driver_location(order_id, lat, lng)` | Met à jour la position du livreur assigné pendant la livraison.                                                                                            |
| Déclencheur de validation des statuts        | Rejette toute transition non autorisée (section 9.2).                                                                                                      |
| Déclencheur updated_at                       | Met à jour automatiquement la date de modification.                                                                                                        |
| Webhook de changement de statut              | Appelle la fonction serveur de notification à chaque changement de statut.                                                                                 |
| Index                                        | Sur Orders(client_id, created_at), Orders(restaurant_id, status), Orders(status), Categories(restaurant_id), MenuItems(category_id) et Addresses(user_id). |

## 14.7 Initialisation de la plateforme

Un script d'initialisation crée les types énumérés, les tables, les politiques de sécurité, les fonctions, les compartiments de stockage et le **compte ADMIN** (création du compte d'authentification et de l'enregistrement correspondant dans Users avec le rôle ADMIN et le statut ACTIVE). Ce script est exécuté une seule fois lors du déploiement de la plateforme.

# 15. Description détaillée des écrans de chaque application

## 15.1 Application Android Client

| **Réf.** | **Écran**                       | **Description et éléments principaux**                                                                                                                                                                                                   |
| -------- | ------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| C-01     | Écran de démarrage              | Logo de l'application ; vérification de la session existante puis redirection vers l'accueil.                                                                                                                                            |
| C-02     | Accueil – restaurants           | Barre de recherche ; liste des restaurants actifs sous forme de cartes (logo, nom, description courte) ; accès au panier et au profil / à la connexion. Accessible sans authentification.                                                |
| C-03     | Détail d'un restaurant          | Image de couverture, logo, nom, description, adresse ; menu organisé par catégories ; bouton « Ajouter » sur chaque plat. Accessible sans authentification.                                                                              |
| C-04     | Fiche plat                      | Feuille modale : image, description, prix, choix de la quantité, ajout au panier.                                                                                                                                                        |
| C-05     | Panier                          | Articles regroupés par restaurant ; modification des quantités ; suppression ; sous-total, frais de livraison et total par restaurant ; bouton « Commander ».                                                                            |
| C-06     | Connexion                       | Champs e-mail et mot de passe ; lien vers l'inscription ; messages d'erreur.                                                                                                                                                             |
| C-07     | Inscription                     | Nom, prénom, e-mail, téléphone, mot de passe ; validation des champs.                                                                                                                                                                    |
| C-08     | Choix de l'adresse sur la carte | Carte avec repère déplaçable ; adresse proposée par géocodage inverse ; saisie du libellé ; enregistrement de la latitude et de la longitude.                                                                                            |
| C-09     | Récapitulatif de commande       | Adresse de livraison, détail par restaurant, total à payer, mode de paiement « à la livraison », bouton de confirmation.                                                                                                                 |
| C-10     | Mes commandes                   | Historique des commandes avec restaurant, date, total et statut.                                                                                                                                                                         |
| C-11     | Suivi d'une commande            | Statut courant et progression ; détail des plats et du total ; carte avec restaurant, adresse et position du livreur en temps réel ; bouton « Annuler » visible uniquement au statut CREATED ; motif affiché si la commande est refusée. |
| C-12     | Profil                          | Informations personnelles modifiables ; accès à la gestion des adresses ; déconnexion.                                                                                                                                                   |
| C-13     | Mes adresses                    | Liste des adresses enregistrées ; ajout d'une adresse via la carte ; suppression.                                                                                                                                                        |

## 15.2 Application Android Livreur

| **Réf.** | **Écran**                        | **Description et éléments principaux**                                                                                                                                                                                  |
| -------- | -------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| L-01     | Écran de démarrage               | Logo ; vérification de la session ; redirection selon le statut du compte.                                                                                                                                              |
| L-02     | Connexion                        | E-mail et mot de passe ; lien vers l'inscription.                                                                                                                                                                       |
| L-03     | Inscription livreur              | Nom, prénom, e-mail, téléphone, mot de passe ; création du compte en statut PENDING.                                                                                                                                    |
| L-04     | Compte en attente / suspendu     | Message indiquant que le compte attend la validation de l'administrateur, ou qu'il est suspendu ; aucun accès aux commandes.                                                                                            |
| L-05     | Commandes disponibles            | Liste des commandes AVAILABLE_FOR_DELIVERY : restaurant, adresse de livraison, montant à encaisser ; actualisation en temps réel.                                                                                       |
| L-06     | Détail d'une commande disponible | Restaurant, adresse de livraison, plats, total à encaisser, carte ; bouton « Accepter » ; message si la commande vient d'être prise par un autre livreur.                                                               |
| L-07     | Mes livraisons                   | Livraisons en cours et livraisons terminées.                                                                                                                                                                            |
| L-08     | Livraison en cours               | Carte avec restaurant, adresse du client et position du livreur ; informations du client (nom, téléphone) ; boutons « Commande récupérée » puis « Commande livrée » ; partage de la position GPS actif pendant l'écran. |
| L-09     | Profil                           | Informations du livreur et déconnexion.                                                                                                                                                                                 |

## 15.3 Espace Web Restaurant

Cette interface est l'espace `RESTAURANT_OWNER` de l'application Web unique. Elle conserve une navigation et des écrans dédiés au restaurant, sans constituer un projet Web distinct.

Après authentification, l'application présente une barre latérale de navigation (Commandes, Mon restaurant, Catégories, Plats) et un en-tête avec le nom du restaurant et le bouton de déconnexion.

| **Réf.** | **Écran**             | **Description et éléments principaux**                                                                                                                                                                      |
| -------- | --------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| R-01     | Connexion             | E-mail et mot de passe ; accès réservé aux comptes RESTAURANT_OWNER.                                                                                                                                        |
| R-02     | Commandes             | Tableau des commandes du restaurant mis à jour en temps réel, avec alerte visuelle à l'arrivée d'une nouvelle commande ; filtre par statut ; actions « Accepter » et « Refuser » sur les commandes CREATED. |
| R-03     | Détail d'une commande | Fenêtre modale : client, plats et quantités, sous-total, frais de livraison, total ; boutons d'acceptation et de refus ; champ obligatoire du motif de refus.                                               |
| R-04     | Mon restaurant        | Formulaire du nom, de la description et de l'adresse ; téléversement du logo et de la couverture ; carte pour placer la position du restaurant.                                                             |
| R-05     | Catégories            | Liste des catégories ; création, modification et suppression.                                                                                                                                               |
| R-06     | Plats                 | Liste des plats filtrable par catégorie ; formulaire de création et de modification (nom, description, prix, catégorie, image) ; bascule disponible / indisponible ; suppression.                           |

## 15.4 Espace Web Administration

Cette interface est l'espace `ADMIN` de la même application Web unique. Elle conserve une navigation et des écrans dédiés à l'administration, sans constituer un projet Web distinct.

Après authentification, l'application présente une barre latérale de navigation (Tableau de bord, Utilisateurs, Restaurants, Restaurateurs, Livreurs, Commandes) et un en-tête avec le bouton de déconnexion.

| **Réf.** | **Écran**             | **Description et éléments principaux**                                                                                                                                                                |
| -------- | --------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| A-01     | Connexion             | E-mail et mot de passe ; accès réservé aux comptes ADMIN.                                                                                                                                             |
| A-02     | Tableau de bord       | Indicateurs : nombre de commandes par statut, nombre d'utilisateurs par rôle, restaurants actifs, livreurs en attente de validation, bénéfice total de la plateforme ; liste des dernières commandes. |
| A-03     | Utilisateurs          | Tableau des utilisateurs avec filtres par rôle et par statut ; suspension et réactivation d'un compte.                                                                                                |
| A-04     | Restaurants           | Liste des restaurants ; création et modification ; activation / désactivation ; paramétrage du taux de commission et des frais de livraison.                                                          |
| A-05     | Comptes restaurateurs | Liste des restaurateurs ; formulaire de création d'un compte et rattachement au restaurant.                                                                                                           |
| A-06     | Comptes livreurs      | Livreurs en attente, actifs et suspendus ; actions « Valider », « Refuser » et « Suspendre ».                                                                                                         |
| A-07     | Commandes             | Tableau de toutes les commandes avec filtres (statut, restaurant, date) ; détail d'une commande avec client, restaurant, livreur, montants et bénéfice.                                               |

# 16. Contraintes techniques

## 16.1 Contraintes imposées

| **Domaine**          | **Contrainte**                                                    |
| -------------------- | ----------------------------------------------------------------- |
| Backend              | Supabase.                                                         |
| Base de données      | PostgreSQL, partagée par les trois applications clientes.         |
| Application Web      | Un seul projet React et Tailwind CSS avec les espaces ADMIN et RESTAURANT_OWNER. |
| Applications Android | Jetpack Compose.                                                  |
| Authentification     | Authentification centralisée avec gestion des rôles utilisateurs. |
| Paiement             | Paiement à la livraison uniquement ; aucun paiement en ligne.     |

## 16.2 Contraintes de réalisation

- **Délai** : du 13 au 24 novembre 2026, soit douze jours calendaires.
- **Ressources** : un seul développeur, qui assure l'analyse, la conception, le développement, les tests et la documentation.
- **Périmètre** : MVP limité aux fonctionnalités décrites dans ce document, avec priorité à un fonctionnement complet de bout en bout plutôt qu'à la sophistication.

## 16.3 Contraintes d'environnement

- Comptes et clés nécessaires : projet Supabase, projet Firebase (notifications) et clé d'API Google Maps ; les quotas gratuits de ces services s'appliquent.
- Connexion Internet requise pour toutes les applications.
- Applications Android : autorisations de localisation (livreur et sélection de l'adresse) et de notifications.
- Outils de développement : Android Studio, Node.js, éditeur de code, Git, interface en ligne de commande de Supabase.

# 17. Exigences de sécurité

| **Domaine**              | **Exigence**                                                                                                                                                                                                                                                              |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Authentification         | Authentification par Supabase Auth (e-mail et mot de passe) ; mots de passe jamais stockés ni visibles dans les tables applicatives ; longueur minimale du mot de passe imposée ; sessions basées sur des jetons JWT à durée limitée avec renouvellement.                 |
| Autorisation par rôle    | Le contrôle d'accès est appliqué dans la base de données par les politiques RLS, et non seulement dans les interfaces : un utilisateur ne peut lire ou modifier que les données autorisées pour son rôle (section 14.5).                                                  |
| Comptes sensibles        | Le compte ADMIN n'est créé que par le script d'initialisation ; les comptes restaurateurs ne sont créés que par l'administrateur via une fonction serveur ; un livreur ne peut agir qu'après validation de son compte.                                                    |
| Protection des secrets   | La clé de service (service_role) de Supabase, la clé du serveur Firebase et les mots de passe initiaux ne sont jamais intégrés aux applications clientes ; ils sont conservés comme secrets des fonctions serveur. Seule la clé publique (anon) est utilisée côté client. |
| Intégrité des opérations | Les modifications de commandes ne passent que par des fonctions qui vérifient le rôle, la propriété de la commande et la validité de la transition de statut ; l'affectation d'un livreur est atomique.                                                                   |
| Validation des données   | Validation côté application et côté base (contraintes NOT NULL, CHECK, clés étrangères, énumérations) ; aucune requête SQL construite par concaténation de saisies utilisateur ; échappement des contenus par React pour limiter les attaques XSS.                        |
| Communications           | Toutes les communications avec Supabase, Firebase et Google Maps se font en HTTPS.                                                                                                                                                                                        |
| Stockage de fichiers     | Compartiments de stockage avec politiques d'écriture limitées au propriétaire du restaurant ; contrôle du type et de la taille des images.                                                                                                                                |
| Données de localisation  | Position du livreur collectée avec son consentement et uniquement pendant une livraison en cours ; accessible seulement au client concerné, au livreur et à l'administrateur.                                                                                             |
| Confidentialité          | Collecte limitée aux données nécessaires au service ; aucune donnée bancaire (paiement à la livraison) ; respect de la loi organique n° 2004-63 relative à la protection des données à caractère personnel.                                                               |
| Clés d'API               | Clé Google Maps restreinte à l'identifiant des applications autorisées.                                                                                                                                                                                                   |

# 18. Critères d'acceptation

Le projet est accepté lorsque l'ensemble des critères ci-dessous est vérifié lors de la démonstration. Chaque critère est tracé au besoin qu'il valide.

## 18.1 Critères fonctionnels

| **ID** | **Critère**                                                                                                                                                                | **Besoins**        |
| ------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| CA-01  | Le compte ADMIN existe après l'initialisation et permet la connexion à l'espace Administration de l'application Web unique.                                                | BF-03, A01         |
| CA-02  | Un utilisateur connecté avec un rôle donné n'accède qu'à son application ; un jeton CLIENT ne permet aucune action d'administration (testé).                               | BF-01, 02          |
| CA-03  | Un visiteur non connecté consulte la liste, la recherche, les détails et le menu des restaurants dans l'application Client, mais est invité à se connecter pour commander. | BF-C01 à C04       |
| CA-04  | Un client s'inscrit, se connecte et modifie son profil.                                                                                                                    | BF-C05 à C07       |
| CA-05  | Le client enregistre une adresse dont la latitude et la longitude proviennent d'un repère placé sur la carte.                                                              | BF-C08             |
| CA-06  | Un panier contenant des plats de deux restaurants crée deux commandes CREATED, chacune avec son sous-total, ses frais de livraison, son total et son bénéfice corrects.    | BF-C09, C10, BF-05 |
| CA-07  | Le client annule une commande au statut CREATED ; l'annulation est refusée dès que la commande est acceptée.                                                               | BF-C11             |
| CA-08  | Le restaurateur crée, modifie et supprime catégories et plats, et téléverse des images affichées dans l'application Client.                                                | BF-R02 à R05       |
| CA-09  | Le restaurateur voit en temps réel une nouvelle commande, l'accepte (elle devient AVAILABLE_FOR_DELIVERY) ou la refuse avec un motif obligatoire que le client peut lire.  | BF-R06 à R09       |
| CA-10  | Un livreur inscrit ne voit aucune commande tant que l'administrateur n'a pas validé son compte ; après validation, il voit les commandes disponibles.                      | BF-L01 à L03, A05  |
| CA-11  | Lorsque deux livreurs acceptent la même commande simultanément, un seul est affecté et l'autre reçoit un message « commande déjà prise » (test de concurrence).            | BF-L04, BF-06      |
| CA-12  | Le livreur assigné fait passer la commande à PICKED_UP puis à DELIVERED ; une transition non autorisée est refusée par la base de données.                                 | BF-L06, BF-06      |
| CA-13  | Pendant la livraison, le client voit sur la carte la position du livreur se mettre à jour.                                                                                 | BF-C13, L07        |
| CA-14  | Le client reçoit une notification push à chaque changement de statut ; les livreurs actifs reçoivent une notification pour une nouvelle commande disponible.               | BF-C14, L08        |
| CA-15  | Le client retrouve ses commandes dans son historique avec leur statut courant.                                                                                             | BF-C12             |
| CA-16  | L'administrateur crée un compte restaurateur utilisable ; consulte et filtre tous les utilisateurs, restaurants et commandes ; suspend et réactive un compte.              | BF-A02 à A06       |
| CA-17  | L'administrateur modifie la commission et les frais de livraison d'un restaurant ; les nouvelles commandes appliquent les nouvelles valeurs sans modifier les anciennes.   | BF-A07             |
| CA-18  | Le tableau de bord affiche des indicateurs cohérents avec les données (commandes par statut, utilisateurs, bénéfice total).                                                | BF-A01             |
| CA-19  | Aucun paiement en ligne n'existe ; le mode de paiement affiché est « à la livraison ».                                                                                     | RG-06              |

## 18.2 Critères non fonctionnels et de livraison

- Les trois applications clientes fonctionnent sur la **même base de données** ; un changement autorisé fait dans l'une est visible dans les autres selon les règles d'accès du rôle.
- Les politiques RLS sont actives sur toutes les tables et vérifiées pour chaque rôle.
- Aucune clé secrète n'est présente dans le code des applications clientes.
- Un **scénario de démonstration complet** se déroule sans erreur : inscription du client, commande auprès de deux restaurants, acceptation par un restaurant et refus par l'autre, prise en charge par un livreur validé, suivi sur carte, livraison et notifications.
- Le code source, les scripts de migration SQL, le présent cahier des charges et le code PlantUML des diagrammes sont livrés.

# 19. Planning prévisionnel

Le développement est planifié du **vendredi 13 novembre 2026 au mardi 24 novembre 2026**, soit douze jours calendaires : onze journées de développement (J1 à J11) et une journée de clôture (J12) consacrée à la finalisation et à la préparation de la soutenance. Le travail est mené par un seul développeur.

| **Jour** | **Date**   | **Activités principales**                                                                                                                                                                                                                                             | **Livrables**                                                   |
| -------- | ---------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------- |
| J1       | Ven. 13/11 | Finalisation du cahier des charges ; création du projet Supabase ; schéma de base de données (types, tables, contraintes) ; script d'initialisation du compte ADMIN.                                                                                                  | Cahier des charges, schéma SQL, projet Supabase.                |
| J2       | Sam. 14/11 | Authentification et rôles ; politiques RLS ; fonctions et déclencheurs métier (création des commandes, transitions, affectation atomique) ; compartiments de stockage ; fonction serveur de création des restaurateurs ; initialisation d'un projet React et des deux projets Android. | Backend fonctionnel et testé ; squelettes des applications.     |
| J3       | Dim. 15/11 | Espace Administration de l'application Web unique : connexion, tableau de bord, utilisateurs, restaurants.                                                                                                                                                           | Écrans de base de l'espace Admin.                                |
| J4       | Lun. 16/11 | Espace Administration : comptes restaurateurs, validation des livreurs, commandes. Début de l'espace Restaurant dans le même projet Web : connexion, informations du restaurant, téléversement d'images.                                                             | Espace Admin complet ; début de l'espace Restaurant.             |
| J5       | Mar. 17/11 | Espace Restaurant du même projet Web : catégories, plats, liste des commandes en temps réel, acceptation et refus avec motif.                                                                                                                                         | Espace Restaurant complet.                                       |
| J6       | Mer. 18/11 | Application Android Client (1/2) : navigation, restaurants, recherche, détail et menu, inscription et connexion.                                                                                                                                                      | Consultation et authentification fonctionnelles.                |
| J7       | Jeu. 19/11 | Application Android Client (2/2) : panier multi-restaurants, adresse sur la carte, commande, historique, annulation, profil.                                                                                                                                          | Passation de commande de bout en bout.                          |
| J8       | Ven. 20/11 | Application Android Livreur (1/2) : inscription, connexion, écran d'attente, commandes disponibles, acceptation.                                                                                                                                                      | Affectation d'une commande par un livreur.                      |
| J9       | Sam. 21/11 | Application Android Livreur (2/2) : mise à jour du statut, partage de la position GPS ; suivi cartographique côté client.                                                                                                                                             | Livraison complète avec suivi sur carte.                        |
| J10      | Dim. 22/11 | Notifications push (Firebase et fonction serveur) ; intégration bout en bout de l'application Web et des deux applications Android.                                                                                                                                   | Notifications opérationnelles ; plateforme intégrée.            |
| J11      | Lun. 23/11 | Tests fonctionnels et de concurrence, vérification des politiques de sécurité, correction des anomalies, jeu de données de démonstration.                                                                                                                             | Plateforme testée ; données de démo.                            |
| J12      | Mar. 24/11 | Finalisation de la documentation et des diagrammes ; répétition du scénario de démonstration ; livraison.                                                                                                                                                             | Livraison finale du projet et du dossier.                       |

## 19.1 Priorisation en cas de retard

Compte tenu du délai court, les fonctionnalités sont classées par ordre de priorité afin de garantir un MVP qui fonctionne :

1. **Priorité 1** – socle : authentification et rôles, restaurants et menus, cycle complet de commande (création, acceptation / refus, affectation, statuts jusqu'à la livraison).
2. **Priorité 2** – panier multi-restaurants, annulation, tableau de bord et gestion administrative, calcul du bénéfice.
3. **Priorité 3** – carte avec suivi du livreur en temps réel et notifications push. En cas de difficulté, un affichage simplifié (position rafraîchie périodiquement, mises à jour du statut dans l'application) est utilisé en attendant.

# 20. Analyse des risques du projet

Chaque risque est évalué selon sa probabilité et son impact (Faible, Moyen, Élevé) ; la criticité résulte de leur combinaison.

| **ID** | **Risque**                                                                                                     | **Probabilité** | **Impact** | **Criticité** | **Mesure de prévention ou de repli**                                                                                                              |
| ------ | -------------------------------------------------------------------------------------------------------------- | --------------- | ---------- | ------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| RK-01  | Délai insuffisant : trois applications clientes à réaliser en douze jours par un seul développeur.              | Élevée          | Élevé      | Critique      | Périmètre MVP strict ; un seul projet Web avec deux espaces par rôle ; ordre de priorités (section 19.1) ; logique métier portée par la base ; composants réutilisables. |
| RK-02  | Complexité du suivi GPS et des cartes (clé d'API, permissions, mises à jour fréquentes).                       | Moyenne         | Élevé      | Élevée        | Réaliser le flux principal d'abord ; test sur appareil réel ; repli sur un rafraîchissement périodique de la position.                            |
| RK-03  | Difficultés de configuration des notifications push (Firebase, fonction serveur).                              | Moyenne         | Moyen      | Moyenne       | Planifier la configuration en début de J10 ; repli sur les mises à jour en temps réel dans l'application.                                         |
| RK-04  | Double affectation d'une commande en cas d'acceptations simultanées.                                           | Faible          | Élevé      | Moyenne       | Mise à jour conditionnelle atomique ; test de concurrence dédié (CA-11).                                                                          |
| RK-05  | Politiques RLS incorrectes entraînant une fuite ou une modification non autorisée de données.                  | Moyenne         | Élevé      | Élevée        | Politiques écrites par table et testées pour chaque rôle ; modifications de commandes uniquement par fonctions ; clé de service jamais exposée.   |
| RK-06  | Dépendance aux services tiers (Supabase, Firebase, Google Maps) : quotas, indisponibilité, clé mal restreinte. | Moyenne         | Moyen      | Moyenne       | Surveillance des quotas ; restriction des clés ; jeu de données de démonstration prêt.                                                            |
| RK-07  | Incohérences entre les applications partageant le même modèle de données.                                      | Moyenne         | Moyen      | Moyenne       | Schéma unique versionné par migrations ; modèle documenté dans ce cahier des charges ; tests d'intégration en J10-J11.                            |
| RK-08  | Refus des permissions de localisation ou de notification sur Android.                                          | Faible          | Moyen      | Faible        | Écrans explicatifs ; comportement dégradé géré sans blocage.                                                                                      |
| RK-09  | Perte du code ou des données de travail.                                                                       | Faible          | Élevé      | Moyenne       | Dépôt Git avec sauvegarde distante ; commits fréquents ; scripts SQL versionnés.                                                                  |
| RK-10  | Problème de connexion Internet lors de la démonstration devant le jury.                                        | Moyenne         | Élevé      | Élevée        | Scénario répété ; connexion de secours ; captures et vidéo de démonstration préparées.                                                            |

# 21. Conclusion

Le présent cahier des charges définit de façon complète le projet **TawsilFood**, une plateforme de livraison de repas reliant clients, restaurants et livreurs à travers trois applications clientes : une application Web unique en React et Tailwind CSS, avec des espaces distincts pour l'ADMIN et le RESTAURANT_OWNER, et deux applications Android en Jetpack Compose, le Client et le Livreur. Les trois applications partagent une base PostgreSQL unique exposée par Supabase.

Il précise le contexte et la problématique, les objectifs et le périmètre du MVP, les quatre rôles utilisateurs et leurs droits, les besoins fonctionnels et non fonctionnels, les règles de gestion (cycle de vie des commandes, panier multi-restaurants, calcul du bénéfice, annulation, refus, affectation unique d'un livreur), l'architecture, le modèle de données, la description des écrans, les exigences de sécurité, les critères d'acceptation, le planning sur douze jours et l'analyse des risques.

Ce document constitue la référence de développement du projet. Les choix retenus – logique critique portée par la base de données, sécurité par rôle au niveau des lignes, temps réel pour le suivi, priorisation des fonctionnalités – visent à livrer, dans un délai très court, une plateforme réellement fonctionnelle de bout en bout, qui sera présentée devant le jury universitaire. Le paiement en ligne, volontairement exclu de ce MVP, pourra être ajouté ultérieurement sans remettre en cause l'architecture proposée.

# Annexe A. Code PlantUML des diagrammes

Les diagrammes référencés en section 12 sont fournis ci-dessous au format PlantUML. Chaque bloc peut être copié dans un fichier .puml puis converti en image (par exemple avec la commande java -jar plantuml.jar fichier.puml, ou avec un serveur PlantUML en ligne) afin d'être inséré dans le rapport.

## A.1 D1 – Diagramme de cas d'utilisation global

```
@startuml
left to right direction
skinparam packageStyle rectangle
actor "Client" as C
actor "Restaurateur" as R
actor "Livreur" as L
actor "Administrateur" as A
```

```
rectangle "Plateforme TawsilFood" {
  usecase "S'authentifier" as UC00
  usecase "S'inscrire" as UC01
  usecase "Consulter et rechercher\ndes restaurants" as UC02
  usecase "Consulter le menu\nd'un restaurant" as UC03
  usecase "Gérer le panier" as UC04
  usecase "Passer une commande" as UC05
  usecase "Choisir l'adresse\nsur la carte" as UC06
  usecase "Annuler une commande\nen attente" as UC07
  usecase "Suivre une commande\n(statut + carte)" as UC08
  usecase "Consulter l'historique" as UC09
  usecase "Gérer le profil" as UC10
```

```
  usecase "Gérer les informations\ndu restaurant" as UC11
  usecase "Gérer les catégories" as UC12
  usecase "Gérer les plats" as UC13
  usecase "Accepter ou refuser\nune commande" as UC14
```

```
  usecase "Consulter les commandes\ndisponibles" as UC15
  usecase "Accepter une commande" as UC16
  usecase "Mettre à jour le statut\nde livraison" as UC17
  usecase "Partager sa position GPS" as UC18
```

```
  usecase "Consulter le dashboard" as UC19
  usecase "Gérer les utilisateurs" as UC20
  usecase "Gérer les restaurants" as UC21
  usecase "Créer un compte restaurateur" as UC22
  usecase "Valider un compte livreur" as UC23
  usecase "Consulter toutes\nles commandes" as UC24
}
```

```
C --> UC01
C --> UC02
C --> UC03
C --> UC04
C --> UC05
C --> UC07
C --> UC08
C --> UC09
C --> UC10
R --> UC11
R --> UC12
R --> UC13
R --> UC14
L --> UC01
L --> UC15
L --> UC16
L --> UC17
A --> UC19
A --> UC20
A --> UC21
A --> UC22
A --> UC23
A --> UC24
```

```
UC05 ..> UC00 : <<include>>
UC05 ..> UC06 : <<include>>
UC07 ..> UC00 : <<include>>
UC08 ..> UC00 : <<include>>
UC09 ..> UC00 : <<include>>
UC10 ..> UC00 : <<include>>
UC11 ..> UC00 : <<include>>
UC12 ..> UC00 : <<include>>
UC13 ..> UC00 : <<include>>
UC14 ..> UC00 : <<include>>
UC15 ..> UC00 : <<include>>
UC16 ..> UC00 : <<include>>
UC17 ..> UC18 : <<include>>
UC19 ..> UC00 : <<include>>
@enduml
```

## A.2 D2 – Diagramme de classes (modèle de données)

```
@startuml
hide circle
skinparam classAttributeIconSize 0
```

```
enum Role {
  ADMIN
  RESTAURANT_OWNER
  CLIENT
  DELIVERY
}
enum UserStatus {
  PENDING
  ACTIVE
  SUSPENDED
}
enum OrderStatus {
  CREATED
  ACCEPTED
  AVAILABLE_FOR_DELIVERY
  ASSIGNED
  PICKED_UP
  DELIVERED
  REJECTED
  CANCELLED
}
```

```
class Users {
  +id : uuid
  +nom : text
  +prenom : text
  +email : text
  +telephone : text
  +role : Role
  +status : UserStatus
  +fcm_token : text
  +created_at : timestamptz
}
class Addresses {
  +id : uuid
  +user_id : uuid
  +label : text
  +adresse : text
  +latitude : double
  +longitude : double
}
class Restaurants {
  +id : uuid
  +nom : text
  +description : text
  +adresse : text
  +latitude : double
  +longitude : double
  +logo_url : text
  +cover_url : text
  +commission_rate : numeric
  +delivery_fee : numeric
  +is_active : boolean
  +owner_id : uuid
}
class Categories {
  +id : uuid
  +restaurant_id : uuid
  +nom : text
}
class MenuItems {
  +id : uuid
  +category_id : uuid
  +nom : text
  +description : text
  +prix : numeric
  +image_url : text
  +is_available : boolean
}
class Orders {
  +id : uuid
  +client_id : uuid
  +restaurant_id : uuid
  +delivery_id : uuid
  +address_id : uuid
  +status : OrderStatus
  +subtotal : numeric
  +delivery_fee : numeric
  +total_price : numeric
  +platform_profit : numeric
  +rejection_reason : text
  +driver_latitude : double
  +driver_longitude : double
  +driver_location_updated_at : timestamptz
  +created_at : timestamptz
  +updated_at : timestamptz
}
class OrderItems {
  +id : uuid
  +order_id : uuid
  +menu_item_id : uuid
  +quantite : int
  +prix_unitaire : numeric
  +commission_amount : numeric
}
```

```
Users "1" -- "0..*" Addresses : possède
Users "1" -- "0..*" Restaurants : gère (owner_id)
Users "1" -- "0..*" Orders : passe (client_id)
Users "0..1" -- "0..*" Orders : livre (delivery_id)
Restaurants "1" -- "0..*" Categories : contient
Categories "1" -- "0..*" MenuItems : regroupe
Restaurants "1" -- "0..*" Orders : reçoit
Addresses "1" -- "0..*" Orders : destination
Orders "1" *-- "1..*" OrderItems : compose
MenuItems "1" -- "0..*" OrderItems : référencé par
Users ..> Role
Users ..> UserStatus
Orders ..> OrderStatus
@enduml
```

## A.3 D3 – Diagramme d'états d'une commande

```
@startuml
[*] --> CREATED : le client passe la commande
CREATED --> ACCEPTED : le restaurant accepte
CREATED --> REJECTED : le restaurant refuse\n(motif obligatoire)
CREATED --> CANCELLED : le client annule
ACCEPTED --> AVAILABLE_FOR_DELIVERY : publication automatique\naux livreurs
AVAILABLE_FOR_DELIVERY --> ASSIGNED : un livreur accepte\n(opération atomique)
ASSIGNED --> PICKED_UP : le livreur récupère la commande
PICKED_UP --> DELIVERED : le livreur livre la commande
REJECTED --> [*]
CANCELLED --> [*]
DELIVERED --> [*]
@enduml
```

## A.4 D4 – Diagramme de séquence – passation d'une commande

```
@startuml
autonumber
actor Client
participant "App Android\nClient" as App
participant "Supabase\n(API + RPC)" as API
database "PostgreSQL" as DB
participant "Edge Function\nNotifications" as EF
participant "Firebase Cloud\nMessaging" as FCM
participant "Web\nRestaurant" as WR
```

```
Client -> App : Valide le panier et choisit l'adresse sur la carte
App -> API : Authentification (JWT)
API --> App : Session valide
App -> API : RPC create_orders(adresse, lignes du panier)
API -> DB : Regroupe par restaurant, calcule sous-total,\nfrais de livraison, total et bénéfice
DB --> API : Une commande CREATED par restaurant
API --> App : Confirmation
DB -> WR : Realtime : nouvelle commande
DB -> EF : Webhook (changement de statut)
EF -> FCM : Envoi de la notification
FCM --> App : Notification "Commande créée"
App --> Client : Affichage du suivi de commande
@enduml
```

## A.5 D5 – Diagramme de séquence – acceptation concurrente d'une commande

```
@startuml
autonumber
actor "Livreur A" as A
actor "Livreur B" as B
participant "Supabase RPC\naccept_delivery" as RPC
database "PostgreSQL" as DB
```

```
A -> RPC : accept_delivery(order_id)
B -> RPC : accept_delivery(order_id)
RPC -> DB : UPDATE orders SET status='ASSIGNED', delivery_id=A\nWHERE id=order_id AND status='AVAILABLE_FOR_DELIVERY'\nAND delivery_id IS NULL
DB --> RPC : 1 ligne modifiée
RPC --> A : Succès : commande assignée
RPC -> DB : UPDATE (même condition) pour le livreur B
DB --> RPC : 0 ligne modifiée
RPC --> B : Erreur : commande déjà prise
@enduml
```

## A.6 D6 – Diagramme de composants – architecture générale

```
@startuml
skinparam componentStyle rectangle
package "Application Web unique (projet React)" {
  [Espace Administration\nRôle ADMIN] as WA
  [Espace Restaurant\nRôle RESTAURANT_OWNER] as WR
}
package "Applications Android" {
  [Android Client\nJetpack Compose] as AC
  [Android Livreur\nJetpack Compose] as AL
}
cloud "Supabase" {
  [Auth\n(JWT + rôles)] as AUTH
  [API REST / RPC] as API
  [Realtime] as RT
  [Storage\n(images)] as ST
  [Edge Functions] as EF
  database "PostgreSQL\n(RLS, triggers, fonctions)" as DB
}
cloud "Services externes" {
  [Firebase Cloud Messaging] as FCM
  [Google Maps Platform] as GM
}
WA --> AUTH
WR --> AUTH
AC --> AUTH
AL --> AUTH
WA --> API
WR --> API
AC --> API
AL --> API
WR --> RT
AC --> RT
AL --> RT
WR --> ST
WA --> EF : création compte\nrestaurateur
API --> DB
RT --> DB
AUTH --> DB
EF --> DB
EF --> FCM : notifications
FCM ..> AC : push
FCM ..> AL : push
WR ..> GM : sélection position
AC ..> GM : cartes
AL ..> GM : cartes
@enduml
```

## A.7 D7 – Diagramme d'activité – inscription et validation d'un livreur

```
@startuml
|Livreur|
start
:Saisit ses informations\net crée son compte;
|Système|
:Crée le compte avec le statut PENDING;
|Livreur|
:Tente de se connecter;
|Système|
if (Statut du compte ?) then (PENDING)
  |Livreur|
  :Écran "Compte en attente de validation";
  |Administrateur|
  :Consulte la liste des livreurs en attente;
  if (Décision ?) then (Valider)
    :Passe le compte à ACTIVE;
  else (Refuser / suspendre)
    :Passe le compte à SUSPENDED;
    |Livreur|
    :Accès refusé;
    stop
  endif
  |Livreur|
  :Se reconnecte;
else (ACTIVE)
endif
|Livreur|
:Accède aux commandes disponibles;
stop
@enduml
```