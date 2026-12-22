package app.evenstar.domain.search.contacts

/** Contact avec un numéro : on ne cherche que ceux qu'on peut appeler ou écrire. */
data class Contact(val name: String, val phone: String)
