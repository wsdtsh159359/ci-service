-libraryjars <java.home>/lib/
-printmapping myapplication.map 
-dontoptimize
-dontshrink
-keepattributes !LocalVariableTable,!LocalVariableTypeTable 
-keeppackagenames
-keepnames class **
-keepclassmembers class ** {
        !private <fields>;
        !private <methods>;
    }
-dontnote