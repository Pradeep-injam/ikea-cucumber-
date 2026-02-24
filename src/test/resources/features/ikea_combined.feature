
Feature: IKEA combined scraping and validations

  @postal
  Scenario: Validate postal code toast message on IKEA home
    Given I open the IKEA India site
    And I accept cookies if present
    When I set the postal code "560075"
    Then I should see a non-empty toast message

  @mega_menu
  Scenario: Open Products and scrape selected mega menu categories into Excel
    Given I open the IKEA India site
    And I accept cookies if present
    When I open the Products mega menu
    Then I scrape the following mega menu categories into Excel:
      | buttonText                 | sheetName                 |
      | Now at IKEA                | Now at IKEA               |
      | Storage & organisation     | Storage & organisation    |
      | Sofas & armchairs          | Sofas & armchairs         |
      | Office furniture & gaming  | Office furniture & gaming |
      | Beds & mattresses          | Beds & mattresses         |

  @home_carousel
  Scenario: From home, open categories by index and scrape carousel cards into Excel
    Given I open the IKEA India site
    And I accept cookies if present
    When I scrape home categories from container "67f7f0f3-9f25-11ea-890b-13e5f5cf410a" into Excel:
      | index | sheetName  |
      | 1     | SOFA       |
      | 2     | BEDS       |
      | 3     | DINING     |
      | 4     | TV Units   |
      | 3     | Mattresses |

  @gift_card
  Scenario: Validate Gift Card form and capture screenshot
    Given I open the IKEA India site
    And I accept cookies if present
    When I navigate to the gift card page
    And I fill gift card details:
      | firstName | lastName | username |
      | Pradeep   | Injam    | injampr  |
    And I save a screenshot to "screenshots/fullpage.png"
    Then I should see a non-empty gift card validation message
