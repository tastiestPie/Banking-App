-- run the following in the terminal to execute the setup script (from the project root):
-- psql -U postgres -d [insert-db-name-here] -f database/postgresql/setup.sql

-- don't forget to add postgres to your PATH variables if you haven't already

\ir create_tables.sql
\ir insert_data.sql