# Change Request --- Roles and Permissions for Shop Management

Type: Change Analysis Input \| Project: Shop Management \| Status: Draft

## Summary

Introduce login and role\-based access control so that Shop Management no longer allows every user full access to products, customers, sales, and financial reports through a single shared console.

Today the application has no authentication and no roles. Any person using the console can add products, change prices, register customers, record sales, and view profit and stock value reports. This change request defines the roles and permissions that must be implemented so access matches real shop job responsibilities.

## Business reason

* Protect cost price, margin, and stock valuation data from staff who only need to ring up sales.
* Prevent accidental or unauthorized price and stock changes during busy counter work.
* Create clear accountability for who performed catalog, customer, and sales actions.
* Align the system with actors already named in existing requirements (Store Owner, Store Manager, Cashier) while keeping the design simple enough for a single\-location shop.

## Current state (as\-is)

* No login screen or user accounts.
* No role or permission checks.
* One shared console menu: Products, Customers, Sales, Reports.
* All features are available to whoever runs the application.
* Actors such as Store Owner, Store Manager, and Cashier appear in requirements and stories as naming only; they are not enforced in code.

## Target state (to\-be)

* Users must sign in before using the application.
* Each user is assigned exactly one primary role (simple model for this release).
* Menus and actions are shown or blocked based on role permissions.
* Unauthorized actions are rejected with a clear message and are not committed to the database.
* Sensitive reporting (profit and stock value) is limited to authorized roles.

## In scope

* User authentication (login with username/email and password).
* Role definitions listed in this document.
* Permission matrix for existing Shop Management capabilities.
* Menu and action enforcement based on role.
* Session end / logout.
* Basic audit of failed authorization attempts (who tried what, when) --- lightweight for this release.

## Out of scope

* Multi\-factor authentication.
* Fine\-grained per\-field permissions beyond the matrix below.
* Multi\-store / multi\-tenant role models.
* External identity provider (SSO / Entra) integration.
* Approval workflows (for example manager approval before price change).
* Returns, voids, refunds, discounts, or tax features (not in current product scope).

## Roles to implement

### ROLE\-01 --- Cashier

Primary job: record sales at the counter.

* Can view products (including stock on hand needed to complete a sale).
* Can view customers and look up a customer by ID.
* Can make a new sale (with existing stock and customer validations).
* Can view all sales and view individual sale details (for counter disputes / receipt checks).
* Cannot add or update products, stock, or prices.
* Cannot add customers (unless Store Manager grants a future exception; for this release Cashier cannot add customers).
* Cannot open Profit report or Stock value report.

### ROLE\-02 --- Store Manager

Primary job: day\-to\-day operations oversight and reporting.

* Has all Cashier permissions.
* Can add customers.
* Can add stock (replenishment) for existing products.
* Can view Profit report and Stock value report.
* Can view product listings including cost price and profit per unit.
* Cannot change cost price or sell price (reserved for Store Owner).
* Cannot add brand\-new products (reserved for Store Owner in this release).

### ROLE\-03 --- Store Owner

Primary job: full commercial control of catalog, pricing, and financial visibility.

* Has all Store Manager permissions.
* Can add new products.
* Can update cost price and sell price.
* Full access to all menus: Products, Customers, Sales, Reports.

## Permission matrix

Legend: Y = allowed \| N = not allowed

| Capability | Cashier | Store Manager | Store Owner |
| --- | --- | --- | --- |
| Login / logout | Y | Y | Y |
| View all products | Y | Y | Y |
| See cost price and profit per unit on product list | N | Y | Y |
| Add new product | N | N | Y |
| Add stock | N | Y | Y |
| Update prices (cost / sell) | N | N | Y |
| View customers | Y | Y | Y |
| Add customer | N | Y | Y |
| Make a new sale | Y | Y | Y |
| View all sales | Y | Y | Y |
| View sale details | Y | Y | Y |
| Profit report | N | Y | Y |
| Stock value report | N | Y | Y |

## Functional requirements

### FR\-RP\-001 --- User authentication before access

Users must successfully authenticate before any Shop Management menu is available. Unauthenticated users must not be able to view products, customers, sales, or reports.

Acceptance criteria:

* Given a user is not logged in, when the application starts, then a login prompt is shown.
* Given invalid credentials, when login is attempted, then access is denied and no business menu is shown.
* Given valid credentials, when login succeeds, then the main menu is shown according to that user\'s role.

### FR\-RP\-002 --- Role assignment on user account

Every active user account must have exactly one primary role: Cashier, Store Manager, or Store Owner.

Acceptance criteria:

* Given a user account, when it is created or updated, then a role value is mandatory.
* Given a logged\-in user, when permissions are evaluated, then the assigned role drives allowed actions.

### FR\-RP\-003 --- Menu visibility by role

The main menu and sub\-menus must only present actions the signed\-in role is allowed to use.

Acceptance criteria:

* Given a Cashier is logged in, when the Reports menu is opened, then Profit report and Stock value are not available.
* Given a Store Owner is logged in, when the Products menu is opened, then Add product, Add stock, and Update prices are available.
* Given a Store Manager is logged in, when the Products menu is opened, then Add stock is available and Update prices is not available.

### FR\-RP\-004 --- Enforce permissions on every action

Permission checks must run when an action is attempted, not only when a menu is displayed, so restricted actions cannot be performed by bypassing the menu.

Acceptance criteria:

* Given a Cashier attempts to update prices (by any available path), when the action is submitted, then it is rejected and no price change is saved.
* Given a Cashier attempts to open the profit report, when the action is requested, then access is denied with a clear message.
* Given an authorized role performs an allowed action, when the action is submitted, then it completes as today.

### FR\-RP\-005 --- Protect sensitive product financial fields

Cost price and profit\-per\-unit information must be hidden from Cashier product views. Sell price and stock may remain visible so sales can be completed.

Acceptance criteria:

* Given a Cashier views products, when the list is displayed, then sell price and stock are shown and cost price / profit per unit are not shown.
* Given a Store Manager or Store Owner views products, when the list is displayed, then cost price and profit per unit are shown as they are today.

### FR\-RP\-006 --- Restrict financial reports

Profit report and Stock value report are limited to Store Manager and Store Owner.

Acceptance criteria:

* Given a Store Manager or Store Owner selects Profit report or Stock value, when the report runs, then results are shown.
* Given a Cashier requests either report, when access is checked, then the request is denied.

### FR\-RP\-007 --- Logout and session end

A signed\-in user must be able to log out. After logout, business menus must not remain usable until a successful login occurs again.

Acceptance criteria:

* Given a user is logged in, when logout is selected, then the session ends and the login prompt is shown.
* Given a user has logged out, when a previous menu action is attempted without logging in again, then it is not executed.

## Impacted areas (expected for Change Analysis)

These existing Shop Management areas are expected to be touched by this change:

* Application entry / main menu (`Main`)
* Product catalog and inventory actions (`ProductManager`, product listing display)
* Customer management actions (`CustomerManager`)
* Sales transaction processing (`SalesManager`, make sale flow)
* Sales reporting and profitability (profit report, stock value report)
* Shared platform / database access pattern (new user/role storage; shared connection still applies)
* New: authentication and authorization components (not present today)

## Data needs (high level)

Minimum user record fields for this release:

* User ID
* Username or email
* Password (stored securely; hashing required --- plain text not acceptable)
* Role (Cashier \| Store Manager \| Store Owner)
* Active flag

## Assumptions

* Single shop / single database deployment.
* One role per user is enough for the first release.
* Existing business rules for sales, stock reduction, and reports remain unchanged; this change only controls who may run them.
* Seed users for each role will be provided for testing.

## Open questions

* Should Cashier be allowed to register a new customer during an active sale if the buyer is not on file?
* Should Store Manager be allowed to add new products, or remain Owner\-only as stated above?
* Is a failed\-login lockout policy required in this release?
* Should authorization failures be written to a durable audit table, or is console/application log enough for now?

## Acceptance summary for Change Analysis

This change is successfully analyzed / implemented when:

* The system can distinguish Cashier, Store Manager, and Store Owner.
* Restricted actions listed in the permission matrix cannot be performed by unauthorized roles.
* Authorized roles can still complete their allowed day\-to\-day workflows (sell, manage stock, maintain catalog, view reports).
* Change Analysis identifies impact on menu navigation, product, customer, sales, and reporting areas rather than treating this as an unrelated feature.
