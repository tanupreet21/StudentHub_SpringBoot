
db = db.getSiblingDB('goalsdb');

db.goals.insertMany([
    { title: "Exercise", category: "HEALTH", status: "OPEN", createdAt: new Date() },
    { title: "Read Book", category: "LEARNING", status: "OPEN", createdAt: new Date() }
]);

print(" Mongo init script executed successfully!");
