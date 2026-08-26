package com.matvappstudio.obdapp.obd.models

import android.annotation.SuppressLint
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

import androidx.room.Ignore

@SuppressLint("KotlinNullnessAnnotation")
@Entity("trouble_codes")
data class Fault(
    val id: Int,
    @PrimaryKey val code: String,
    val title: String,
    @ColumnInfo("title_ru") val titleRu: String,
    val description: String?,
    @ColumnInfo("description_ru") val descriptionRu: String,
    @Ignore var status: FaultStatus = FaultStatus.CONFIRMED
) {
    // Secondary constructor for Room as it can't handle default values with @Ignore easily in data classes sometimes
    constructor(id: Int, code: String, title: String, titleRu: String, description: String?, descriptionRu: String) : 
        this(id, code, title, titleRu, description, descriptionRu, FaultStatus.CONFIRMED)
}


//TableInfo{name='trouble_codes', columns={code=Column{name='code', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=1, defaultValue='undefined'},          title_ru=Column{name='title_ru', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},          description=Column{name='description', type='TEXT', affinity='2', notNull=false, primaryKeyPosition=0, defaultValue='undefined'}, created_at=Column{name='created_at', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},      id=Column{name='id', type='INTEGER', affinity='3', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},   title=Column{name='title', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},           description_ru=Column{name='description_ru', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}, updated_at=Column{name='updated_at', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}}, foreignKeys=[], indices=[]}
// Found:
//TableInfo{name='trouble_codes', columns={code=Column{name='code', type='varchar (255)', affinity='2', notNull=true, primaryKeyPosition=1, defaultValue='undefined'}, title_ru=Column{name='title_ru', type='varchar (255)', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}, description=Column{name='description', type='text', affinity='2', notNull=false, primaryKeyPosition=0, defaultValue='undefined'}, created_at=Column{name='created_at', type='timestamp', affinity='1', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}, id=Column{name='id', type='int (11)', affinity='3', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},  title=Column{name='title', type='varchar (255)', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},  description_ru=Column{name='description_ru', type='text', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}, updated_at=Column{name='updated_at', type='timestamp', affinity='1', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}}, foreignKeys=[], indices=[]}
//