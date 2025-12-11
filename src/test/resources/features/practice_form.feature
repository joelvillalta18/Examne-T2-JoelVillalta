Feature: Registro en formulario de práctica
  Como usuario del sistema
  Quiero completar el formulario de registro
  Para validar el funcionamiento del formulario en diferentes escenarios

  Scenario: Registro exitoso con campos obligatorios
    Given que el usuario abre el formulario de registro
    When completa los campos obligatorios:
      | firstName | cristian        |
      | lastName  | Lopez       |
      | gender    | Male        |
      | mobile    | 9832914321  |
    And envía el formulario
    Then debería visualizar un mensaje o modal de registro exitoso

  Scenario: Registro con campos adicionales
    Given que el usuario abre el formulario de registro
    When completa los campos obligatorios:
      | firstName | Soila       |
      | lastName  | Perez      |
      | gender    | Female      |
      | mobile    | 2987489323  |
    And completa los campos adicionales:
      | email           | gian@test.com        |
      | hobbies         | Reading               |
      | currentAddress  | Calle 1234 - Callao      |
    And envía el formulario
    Then debería visualizar un mensaje o modal de registro exitoso

  Scenario: Validación de formulario incompleto
    Given que el usuario abre el formulario de registro
    When intenta enviar el formulario sin llenar los campos obligatorios
    Then el formulario no debe enviarse correctamente