package tg.oualoumi.djeupisne.bumayeapp.models

import java.io.Serializable

data class Client(
    val id: Int,
    var nomPrenoms: String,
    var telephone: String,
    var dateCommande: String = "",
    var dateLivraison: String = "",
    var sommeTotale: Double = 0.0,
    var avance: Double = 0.0,
    var reste: Double = 0.0,
    var photoPath: String = "",
    var epaule: String = "",
    var poitrine: String = "",
    var longueurTaille: String = "",
    var tourVentrale: String = "",
    var hanche: String = "",
    var longueurCorsage: String = "",
    var ceinture: String = "",
    var longueurJupe: String = "",
    var longueurRobe: String = "",
    var longueurManche: String = "",
    var tailleManche: String = "",
    var longueurPantalon: String = "",
    var longueurRobeCourte: String = "",
    var tourCuisson: String = "",
    var longueurGenoux: String = "",
    var tourGenoux: String = "",
    var bas: String = "",
    var autresMesures: String = ""
) : Serializable