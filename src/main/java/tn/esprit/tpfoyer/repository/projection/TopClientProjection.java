package tn.esprit.tpfoyer.repository.projection;

/**
 * Projection d'un client et de son nombre de réservations (classement top clients).
 */
public interface TopClientProjection {

    Long getIdClient();

    String getNom();

    String getPrenom();

    Long getNombreReservations();
}
