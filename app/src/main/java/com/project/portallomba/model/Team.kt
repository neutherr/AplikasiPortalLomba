package com.project.portallomba.model

import java.util.ArrayList

class Team {
    var id: String = ""
    var id_lomba : String = ""
    var instansi : String = ""
    var id_user : String = ""
    var name_lomba :String = ""
    var anggota_team : ArrayList<AnggotaTeam>? = null
}