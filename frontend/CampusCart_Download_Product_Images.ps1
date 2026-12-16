$ErrorActionPreference = 'Continue'
$ImageFolder = Join-Path $PSScriptRoot 'images'
New-Item -ItemType Directory -Force -Path $ImageFolder | Out-Null

# Downloads one separate illustrative product photo per available CampusCart product.
# Source: LoremFlickr keyword photo endpoint. Review the images before presenting the project.
$products = @(
    @{ id = 101; name = 'Arduino UNO Starter Kit'; query = 'arduino uno electronics circuit board' },
    @{ id = 139; name = 'Engineering Mathematics Book'; query = 'engineering mathematics textbook' },
    @{ id = 140; name = 'Python Programming Guide'; query = 'python programming book' },
    @{ id = 141; name = 'ESP8266 NodeMCU Board'; query = 'esp8266 nodemcu development board' },
    @{ id = 142; name = 'Raspberry Pi Pico'; query = 'raspberry pi pico microcontroller' },
    @{ id = 143; name = 'Breadboard 830 Points'; query = 'electronics breadboard' },
    @{ id = 144; name = 'Jumper Wires Kit'; query = 'jumper wires electronics' },
    @{ id = 146; name = 'LDR Sensor Module'; query = 'ldr light sensor module electronics' },
    @{ id = 147; name = 'Bluetooth HC-05 Module'; query = 'hc05 bluetooth module electronics' },
    @{ id = 148; name = 'USB Type-C Hub'; query = 'usb c hub adapter' },
    @{ id = 149; name = 'Engineering Drawing Set'; query = 'engineering drawing instruments set' },
    @{ id = 150; name = 'Classmate Notebook Pack'; query = 'school college notebooks' },
    @{ id = 151; name = 'A4 Practical File Set'; query = 'a4 practical file folders' },
    @{ id = 152; name = 'Blue Pen Pack'; query = 'blue ballpoint pens pack' },
    @{ id = 153; name = 'Highlighter Set'; query = 'highlighter marker pens' },
    @{ id = 154; name = 'Sticky Notes Pack'; query = 'sticky notes stationery' },
    @{ id = 155; name = 'Mechanical Pencil Set'; query = 'mechanical pencils set' },
    @{ id = 156; name = 'College Backpack'; query = 'college student backpack' },
    @{ id = 157; name = 'Study Desk Lamp'; query = 'study desk lamp' },
    @{ id = 158; name = 'Hostel Storage Box'; query = 'plastic storage organizer box' },
    @{ id = 159; name = 'Electric Extension Board'; query = 'electrical extension power strip' },
    @{ id = 160; name = 'Stainless Steel Water Bottle'; query = 'stainless steel water bottle' },
    @{ id = 161; name = 'Bedside Organizer'; query = 'bedside desk organizer' },
    @{ id = 162; name = 'Laundry Bag'; query = 'laundry bag' },
    @{ id = 163; name = 'Badminton Racket'; query = 'badminton racket' },
    @{ id = 164; name = 'Cricket Bat'; query = 'cricket bat' },
    @{ id = 165; name = 'Football'; query = 'football soccer ball' },
    @{ id = 166; name = 'Badminton Shuttle Pack'; query = 'badminton shuttlecock' },
    @{ id = 167; name = 'Skipping Rope'; query = 'skipping rope fitness' },
    @{ id = 168; name = 'Sports Shoes'; query = 'sports running shoes' },
    @{ id = 169; name = 'Campus Hoodie'; query = 'college hoodie sweatshirt' },
    @{ id = 170; name = 'College T-Shirt'; query = 'plain college t shirt' },
    @{ id = 171; name = 'Casual Jeans'; query = 'blue denim jeans' },
    @{ id = 172; name = 'College Cap'; query = 'baseball cap' },
    @{ id = 173; name = 'Casual Sneakers'; query = 'casual sneakers shoes' },
    @{ id = 174; name = 'Denim Jacket'; query = 'denim jacket' },
    @{ id = 175; name = 'Scientific Calculator'; query = 'scientific calculator' },
    @{ id = 176; name = 'Wireless Headphones'; query = 'wireless over ear headphones' },
    @{ id = 177; name = 'Laptop Sleeve'; query = 'laptop protective sleeve' },
    @{ id = 178; name = 'Mobile Stand'; query = 'phone mobile stand' },
    @{ id = 179; name = 'Wireless Mouse'; query = 'wireless computer mouse' },
    @{ id = 180; name = 'USB Flash Drive 64GB'; query = 'usb flash drive' },
    @{ id = 181; name = 'Keychain Set'; query = 'keychain set' },
    @{ id = 182; name = 'DSA Notes'; query = 'data structures algorithms study notes' },
    @{ id = 183; name = 'Table'; query = 'study table furniture' },
    @{ id = 184; name = 'Sanskar'; query = 'casual clothing shirt' },
    @{ id = 185; name = 'Test calculator'; query = 'scientific calculator' },
    @{ id = 186; name = 'Intex Headphone'; query = 'wired headphones' }
)

foreach ($p in $products) {
    $destination = Join-Path $ImageFolder ($p.id.ToString() + '.jpg')
    $encodedQuery = [uri]::EscapeDataString($p.query)
    $url = "https://loremflickr.com/700/700/$encodedQuery?lock=$($p.id)"
    try {
        Write-Host "Downloading $($p.id) - $($p.name) ..."
        Invoke-WebRequest -Uri $url -OutFile $destination -MaximumRedirection 10 -TimeoutSec 45
        $bytes = (Get-Item $destination).Length
        if ($bytes -lt 5000) {
            Remove-Item $destination -Force
            Write-Warning "Skipped $($p.id): downloaded file looks too small."
        } else {
            Write-Host "Saved: $destination"
        }
    } catch {
        if (Test-Path $destination) { Remove-Item $destination -Force }
        Write-Warning "Failed for $($p.id) - $($p.name): $($_.Exception.Message)"
    }
}

Write-Host ''
Write-Host 'Finished. Check frontend\images for the downloaded JPG files.'
Write-Host 'Some photos may be representative rather than the exact brand/model; inspect them before your demo.'
