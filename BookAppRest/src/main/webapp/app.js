const form = document.getElementById('bookForm');
const formatSelector = document.getElementById('formatSelector');
const requestFormatSelector = document.getElementById('requestFormatSelector');
const bookTableBody = document.getElementById('bookTableBody');
const apiUrl = "Bookapi";

let currentFormat = 'json';
let currentRequestFormat = 'json';

formatSelector.addEventListener('change', function () {
    currentFormat = formatSelector.value;
    loadBooks();
});

requestFormatSelector.addEventListener('change', function () {
    currentRequestFormat = requestFormatSelector.value;
});

form.addEventListener('submit', function (e) {
    e.preventDefault();

    const book = {
        title: document.getElementById('title').value,
        author: document.getElementById('author').value,
        date: document.getElementById('date').value,
        genres: document.getElementById('genres').value,
        characters: document.getElementById('characters').value,
        synopsis: document.getElementById('synopsis').value
    };

    const id = document.getElementById('bookId').value;
    const overrideMethod = id ? 'PUT' : 'POST';

    if (id) {
        book.id = parseInt(id);
    }

    let headers = {};
    let body = "";

    if (currentRequestFormat === 'json') {
        headers['Content-Type'] = 'application/json';
        body = JSON.stringify(book);
    } else if (currentRequestFormat === 'xml') {
        headers['Content-Type'] = 'application/xml';
        body = `<book>
<id>${book.id || 0}</id>
<title>${book.title}</title>
<author>${book.author}</author>
<date>${book.date}</date>
<genres>${book.genres}</genres>
<characters>${book.characters}</characters>
<synopsis>${book.synopsis}</synopsis>
</book>`;
    } else if (currentRequestFormat === 'text') {
        headers['Content-Type'] = 'text/plain';
        const fields = [book.id || 0, book.title, book.author, book.date, book.genres, book.characters, book.synopsis];
        body = fields.map(f => {
            f = String(f);
            return f.includes(',') || f.includes('"') || f.includes('\n') ? `"${f.replace(/"/g, '""')}"` : f;
        }).join(',');
    }

    fetch(apiUrl + "?format=" + currentFormat + "&_method=" + overrideMethod, {
        method: "POST",
        headers: headers,
        body: body
    }).then(function () {
        form.reset();
        document.getElementById('bookId').value = '';
        loadBooks();
    });
});

function loadBooks() {
    fetch(apiUrl + "?format=" + currentFormat)
        .then(res => res.text())
        .then(data => {
            if (currentFormat === 'json') {
                renderBooks(JSON.parse(data));
            } else if (currentFormat === 'xml') {
                const parser = new DOMParser();
                const xmlDoc = parser.parseFromString(data, "text/xml");
                const bookNodes = xmlDoc.getElementsByTagName("book");
                const books = [];
                for (let i = 0; i < bookNodes.length; i++) {
                    const b = bookNodes[i];
                    const getTagValue = (parent, tag) => {
                        const els = parent.getElementsByTagName(tag);
                        return els.length > 0 ? els[0].textContent : '';
                    };
                    books.push({
                        id: getTagValue(b, "id"),
                        title: getTagValue(b, "title"),
                        author: getTagValue(b, "author"),
                        date: getTagValue(b, "date"),
                        genres: getTagValue(b, "genres"),
                        characters: getTagValue(b, "characters"),
                        synopsis: getTagValue(b, "synopsis")
                    });
                }
                renderBooks(books);
            } else {
                const lines = data.trim().split('\n');
                const books = lines.map(line => {
                    const parts = parseCSVLine(line);
                    return {
                        id: parts[0],
                        title: parts[1],
                        author: parts[2],
                        date: parts[3],
                        genres: parts[4],
                        characters: parts[5],
                        synopsis: parts[6]
                    };
                });
                renderBooks(books);
            }
        });
}

function renderBooks(books) {
    bookTableBody.innerHTML = '';
    books.forEach(b => {
        const row = document.createElement('tr');
        row.innerHTML =
            "<td>" + b.id + "</td>" +
            "<td>" + b.title + "</td>" +
            "<td>" + b.author + "</td>" +
            "<td>" + b.date + "</td>" +
            "<td>" + b.genres + "</td>" +
            "<td>" + b.characters + "</td>" +
            "<td>" + b.synopsis + "</td>" +
            "<td class='actions'>" +
            "<button onclick='editBook(" + b.id + ")'>Edit</button>" +
            "<button onclick='deleteBook(" + b.id + ")'>Delete</button>" +
            "</td>";
        bookTableBody.appendChild(row);
    });
}

function editBook(id) {
    fetch(apiUrl + "?id=" + id + "&format=json")
        .then(res => res.json())
        .then(book => {
            document.getElementById('bookId').value = book.id;
            document.getElementById('title').value = book.title;
            document.getElementById('author').value = book.author;
            document.getElementById('date').value = book.date;
            document.getElementById('genres').value = book.genres;
            document.getElementById('characters').value = book.characters;
            document.getElementById('synopsis').value = book.synopsis;
        });
}

function deleteBook(id) {
    if (!confirm("Are you sure you want to delete this book?")) return;

    fetch(apiUrl + "?id=" + id + "&format=" + currentFormat + "&_method=DELETE", {
        method: "POST"
    }).then(() => {
        loadBooks();
    });
}

const searchInput = document.getElementById('searchInput');

searchInput.addEventListener('input', function () {
    const query = searchInput.value.trim();

    if (!query) {
        loadBooks();
        return;
    }

    let url = apiUrl + "?format=" + currentFormat;

    if (!isNaN(query)) {
        url += "&id=" + query;

        fetch(url)
            .then(res => res.text())
            .then(data => {
                if (currentFormat === 'json') {
                    renderBooks([JSON.parse(data)]);
                } else if (currentFormat === 'xml') {
                    const parser = new DOMParser();
                    const xmlDoc = parser.parseFromString(data, "text/xml");
                    const b = xmlDoc.getElementsByTagName("book")[0];
                    if (b) {
                        const get = tag => {
                            const el = b.getElementsByTagName(tag);
                            return el.length > 0 ? el[0].textContent : '';
                        };
                        renderBooks([{
                            id: get("id"),
                            title: get("title"),
                            author: get("author"),
                            date: get("date"),
                            genres: get("genres"),
                            characters: get("characters"),
                            synopsis: get("synopsis")
                        }]);
                    } else {
                        renderBooks([]);
                    }
                } else {
                    const parts = parseCSVLine(data.trim());
                    if (parts.length >= 7) {
                        const [id, title, author, date, genres, characters, synopsis] = parts;
                        renderBooks([{ id, title, author, date, genres, characters, synopsis }]);
                    } else {
                        renderBooks([]);
                    }
                }
            });

    } else {
        url += "&title=" + encodeURIComponent(query);

        fetch(url)
            .then(res => res.text())
            .then(data => {
                if (currentFormat === 'json') {
                    renderBooks(JSON.parse(data));
                } else if (currentFormat === 'xml') {
                    const parser = new DOMParser();
                    const xmlDoc = parser.parseFromString(data, "text/xml");
                    const bookNodes = xmlDoc.getElementsByTagName("book");
                    const books = [];
                    for (let i = 0; i < bookNodes.length; i++) {
                        const b = bookNodes[i];
                        const get = tag => {
                            const el = b.getElementsByTagName(tag);
                            return el.length > 0 ? el[0].textContent : '';
                        };
                        books.push({
                            id: get("id"),
                            title: get("title"),
                            author: get("author"),
                            date: get("date"),
                            genres: get("genres"),
                            characters: get("characters"),
                            synopsis: get("synopsis")
                        });
                    }
                    renderBooks(books);
                } else {
                    const lines = data.trim().split('\n');
                    const books = lines.map(line => {
                        const parts = parseCSVLine(line);
                        return {
                            id: parts[0],
                            title: parts[1],
                            author: parts[2],
                            date: parts[3],
                            genres: parts[4],
                            characters: parts[5],
                            synopsis: parts[6]
                        };
                    });
                    renderBooks(books);
                }
            });
    }
});

// CSV parser that supports quoted fields with commas, quotes, or newlines
function parseCSVLine(line) {
    const result = [];
    let current = '';
    let inQuotes = false;

    for (let i = 0; i < line.length; i++) {
        const char = line[i];
        if (char === '"') {
            if (inQuotes && line[i + 1] === '"') {
                current += '"';
                i++;
            } else {
                inQuotes = !inQuotes;
            }
        } else if (char === ',' && !inQuotes) {
            result.push(current);
            current = '';
        } else {
            current += char;
        }
    }
    result.push(current);
    return result;
}

// Load books initially
loadBooks();
