Dirigirse a intstancias -> plantilla de lanzamiento
crear plantilla
ingresar nombre de plantilla
imágenes de aplicaciones ingresar Linux 2023
tipo de instancio ingresar
par de llaves creadas
en configuración de red poner la VPC creada
seleccionar grupo seguridad creado
crear plantilla

-------------------------------------------

dirigirse a autoscaling
ingresar nombre
seleccionar plantilla
verificar si es el grupo de seguridad que se esta usando
siguiente
en red seleccionar vpc creada
seleccionar ambas subredes
seleccionar mejor esfuerzo equilibrado
balance de carga si/no
siguiente
en capacidad deseada se ingresa 2
deseada minima 1 y deseada maxima 3 
política de escalado seguimiento
uso de cpu 85
finalice y lanze 
porcentaje de estado 90
siguiente x2
crear autoscaling

isntancias

seleccionar instancia 

acciones 

asociar a grupo de scaling creado 

asociar

para verificar 


