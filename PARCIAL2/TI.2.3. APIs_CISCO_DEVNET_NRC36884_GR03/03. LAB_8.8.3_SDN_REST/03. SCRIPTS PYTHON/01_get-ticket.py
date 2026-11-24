# Parte 5, paso 1: solicitar un ticket de servicio (POST /api/v1/ticket)
from comun import obtener_ticket

serviceTicket = obtener_ticket()
print('The service ticket number is:', serviceTicket)
