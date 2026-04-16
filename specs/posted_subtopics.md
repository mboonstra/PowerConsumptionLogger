## Subtopics posted to by data source

| topic                              | explanation                                                            | example json body                                                  |
|------------------------------------|------------------------------------------------------------------------|--------------------------------------------------------------------|
| DSMR-API/identification            | unique id of the device                                                | {"identification":[{"value":"KFM5KAIFA-METER"}]}                   |
| DSMR-API/timestamp                 | timestamp, formatted yyMMddHHmmss, if appended by "W" it's winter time | {"timestamp":[{"value":"260126152343W"}]}                          |
| DSMR-API/energy_delivered_tariff1  | kWh supplied from grid at energy price rate #1                         | {"energy_delivered_tariff1":[{"value":2765.970,"unit":"kWh"}]}     |
| DSMR-API/energy_delivered_tariff2  | kWh supplied from grid at energy price rate #2                         | {"energy_delivered_tariff2": [{"value": 3187.090, "unit": "kWh"}]} |
| DSMR-API/energy_returned_tariff1   | kWh returned to grid at energy price rate #1                           | {"energy_returned_tariff1": [{"value": 1069.677, "unit": "kWh"}]}  |
| DSMR-API/energy_returned_tariff2   | kWh returned to grid at energy price rate #2                           | {"energy_returned_tariff2": [{"value": 2233.744, "unit": "kWh"}]}  |
| DSMR-API/electricity_tariff        | Current energy price rate: 1/2                                         | {"electricity_tariff": [{"value": "0002"}]}                        |
| DSMR-API/power_delivered           | Current net power delivered by the grid                                | {"power_delivered": [{"value": 0.408, "unit": "kW"}]}              |
| DSMR-API/power_returned            | Current net power returned to the grid                                 | {"power_returned": [{"value": 0.000, "unit": "kW"}]}               |
| DSMR-API/electricity_failures      | Number of electricity supply failures                                  | {"electricity_failures": [{"value": 1}]}                           |
| DSMR-API/electricity_long_failures | Number of electricity supply failures of long duration (?)             | {"electricity_long_failures": [{"value": 0}]}                      |
| DSMR-API/voltage_l1                | Voltage of phase 1 electricity supply                                  | {"voltage_l1": [{"value": 234.700, "unit": "V"}]}                  |
| DSMR-API/voltage_l2                | Voltage of phase 2 electricity supply                                  | {"voltage_l2": [{"value": 235.100, "unit": "V"}]}                  |
| DSMR-API/voltage_l3                | Voltage of phase 3 electricity supply                                  | {"voltage_l3": [{"value": 234.600, "unit": "V"}]}                  |
| DSMR-API/current_l1                | Current of phase 1 electricity supply in Amps (usually 0 or 1)         | {"current_l1": [{"value": 0.000, "unit": "A"}]}                    |
| DSMR-API/current_l2                | Current of phase 2 electricity supply in Amps (usually 0 or 1)         | {"current_l2": [{"value": 1.000, "unit": "A"}]}                    |
| DSMR-API/current_l3                | Current of phase 3 electricity supply in Amps (usually 0 or 1)         | {"current_l3": [{"value": 1.000, "unit": "A"}]}                    |
| DSMR-API/power_delivered_l1        | Power consumed by devices on phase 1 in kW                             | {"power_delivered_l1": [{"value": 0.132, "unit": "kW"}]}           |
| DSMR-API/power_delivered_l2        | Power consumed by devices on phase 2 in kW                             | {"power_delivered_l2": [{"value": 0.161, "unit": "kW"}]}           |
| DSMR-API/power_delivered_l3        | Power consumed by devices on phase 3 in kW                             | {"power_delivered_l3": [{"value": 0.078, "unit": "kW"}]}           |
| DSMR-API/power_returned_l1         | Power returned by devices on phase 1 in kW                             | {"power_returned_l1": [{"value": 0.000, "unit": "kW"}]}            |
| DSMR-API/power_returned_l2         | Power returned by devices on phase 2 in kW                             | {"power_returned_l2": [{"value": 0.000, "unit": "kW"}]}            |
| DSMR-API/power_returned_l3         | Power returned by devices on phase 3 in kW                             | {"power_returned_l3": [{"value": 0.000, "unit": "kW"}]}            |
