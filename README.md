# Video Game Store





##  The Video Game Store is a Spring Boot API for browsing console games, PC games, and gaming accessories. Shoppers can filter the catalog by category, and price. Administrators can manage categories and update product details, including inventory.



## Features

- Browse all categories, open one by ID, or view the products in a category.
- Allow administrators to create, edit, and delete categories.
- Return `404 Not Found` for an unknown category and an empty list for an existing category with no products.
- Return `401 Unauthorized` when a category change has no login token and `403 Forbidden` when a regular user tries to make the change.
- The search method filtered out every product that wasn't featured. I removed that extra filter so all matching products can appear.
-  Editing a product returned `200 OK`, but the old stock count stayed in the database. I added the missing stock assignment before saving the product.
- I added tests for unfiltered searches, individual and combined filters, exact price limits, and stock changes on an existing product.

## User Stories

- As a shopper, I want to browse games by category so I can find titles for my platform.
- As a shopper, I want to combine price and subcategory filters so I can find games that fit my budget and interests.
- As a shopper, I want to see every matching game, including games that aren't featured.
- As an administrator, I want to add, edit, and remove categories so I can keep the catalog organized.
- As an administrator, I want stock changes to persist so shoppers see the correct inventory.
## Setup

### Prerequisites

- Java 17 (Amazon Corretto)
- [IntelliJ IDEA](https://www.jetbrains.com/idea/download/)
- MySQL Server and MySQL Workbench
- [Insomnia](https://insomnia.rest/) for API testing


### Running the application

1. Clone this repository or download and extract the ZIP file.
2. In IntelliJ, select File > Open and choose the API folder containing `pom.xml`. Wait for Maven to load the dependencies.
3. In Run > Edit Configurations, set `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` for your local MySQL account. Set `JWT_SECRET` to a private Base64-encoded signing key generated from at least 64 random bytes(Keep these values out of Git).

### Data and configuration



- receipts folder belongs in the project root, next to pom.xml. Will be read by program at Start.
## Technologies Used

- Java 17, Spring Boot, and Maven
- Spring Data JPA and MySQL
- Spring Security and JSON Web Tokens (JWT)
- JUnit and Mockito
- IntelliJ IDEA, MySQL Workbench, Insomnia, Git, and GitHub
<!-- Add anything else you used: a library, Maven plugins, an external tool. For a console app this list is short. That is fine. -->

## Demo

<!-- Pictures of the app running: the console for a console app, Insomnia or Swagger for an API.
     Screenshots are enough; a GIF is a bonus.
     1. Create a folder named `images` at the project root, next to `pom.xml`.
     2. Take screenshots of the app in the IntelliJ console (the menu, one feature, one error message):
          Windows: Win + Shift + S, drag a rectangle, then paste into Paint and save as PNG, or open the
                   notification and save. Save into the `images` folder.
          Mac:     Shift + Cmd + 4, drag a rectangle. The file lands on the Desktop; move it into `images`.
     3. Name the files by what they show: `images/menu.png`, `images/search.png`.
     4. Reference each one below with a relative path. No spaces in file names.
     5. Commit the images with the rest of your work (Git > Commit shows them as unversioned files: tick them).
     Optional GIF: LICEcap (free, Windows and Mac, <https://www.cockos.com/licecap/>) records a region of the
     screen straight to a .gif. Keep it under 10 seconds and under 10 MB, save it into `images`. -->

![Main menu](images/menu.png)

![One feature in action](images/filter.png)

## A piece of code I am proud of

<!-- Paste one short block of your own code (5 to 15 lines) between the three backticks, then write two
     or three sentences: what it does and why you chose to write it that way. This is what you show on
     demo day and what you talk about in an interview. -->

```java
 @DeleteMapping("/{id}")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<Void> deleteCategory(@PathVariable int id)
{
    // Check first because deleteById silently skips missing rows.
    if (categoryService.getById(id) == null)
    {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                "No category with id " + id);
    }

    categoryService.delete(id);
    return ResponseEntity.noContent().build();
}


```
- I choose this because in this whole project this was for sure the hardest thing to get right.
## Future Work

- Future Things a would like to add to this project is

1. A shopping cart saving each user's selected games and quantities in MySQL so the cart is still there after the next login.
2. User profiles which wikl let signed-in customers view and update their own contact and shipping information.
3. A Checkout to turn the cart into an order with one line per product, and then clear the cart after the order is saved.


## Resources




- [Year Up Java Fall 2026 course hub](https://raymaroun.github.io/yearup-java-fall2026/)
- [Video Game Store project board](https://github.com/users/destrockedo/projects/17/views/1)
- [Local Swagger UI](http://localhost:8080/swagger-ui.html)

## Author

<!-- Your name and, if you like, your GitHub profile link. For a team workshop, one line per person with what each one built. -->

- **Isaiah Covington**