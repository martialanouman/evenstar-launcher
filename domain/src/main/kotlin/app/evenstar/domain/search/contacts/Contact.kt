package app.evenstar.domain.search.contacts

/** Contact avec un numéro : on ne cherche que ceux qu'on peut appeler ou écrire. [id] l'identifie sur le téléphone. */
data class Contact(val id: Long, val name: String, val phone: String)
