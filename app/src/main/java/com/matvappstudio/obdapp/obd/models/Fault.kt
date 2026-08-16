package com.matvappstudio.obdapp.obd.models

import android.annotation.SuppressLint
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@SuppressLint("KotlinNullnessAnnotation")
@Entity("trouble_codes")
class Fault(
    val id: Int,
    @PrimaryKey val code: String,
    val title: String,
    @ColumnInfo("title_ru") val titleRu: String,
    val description: String?,
    @ColumnInfo("description_ru") val descriptionRu: String,
//    @ColumnInfo("created_at") val createAt: String,
//    @ColumnInfo("updated_at") val updatedAt: String
//    val units: Any? = null,
//    @ColumnInfo("file_name") val fileName: Any? = null,
//    @ColumnInfo("brand_id") val brandId: Any? = null,
//    val formula: Any? = null
) {
}


//TableInfo{name='trouble_codes', columns={code=Column{name='code', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=1, defaultValue='undefined'},          title_ru=Column{name='title_ru', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},          description=Column{name='description', type='TEXT', affinity='2', notNull=false, primaryKeyPosition=0, defaultValue='undefined'}, created_at=Column{name='created_at', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},      id=Column{name='id', type='INTEGER', affinity='3', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},   title=Column{name='title', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},           description_ru=Column{name='description_ru', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}, updated_at=Column{name='updated_at', type='TEXT', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}}, foreignKeys=[], indices=[]}
// Found:
//TableInfo{name='trouble_codes', columns={code=Column{name='code', type='varchar (255)', affinity='2', notNull=true, primaryKeyPosition=1, defaultValue='undefined'}, title_ru=Column{name='title_ru', type='varchar (255)', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}, description=Column{name='description', type='text', affinity='2', notNull=false, primaryKeyPosition=0, defaultValue='undefined'}, created_at=Column{name='created_at', type='timestamp', affinity='1', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}, id=Column{name='id', type='int (11)', affinity='3', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},  title=Column{name='title', type='varchar (255)', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'},  description_ru=Column{name='description_ru', type='text', affinity='2', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}, updated_at=Column{name='updated_at', type='timestamp', affinity='1', notNull=true, primaryKeyPosition=0, defaultValue='undefined'}}, foreignKeys=[], indices=[]}
//