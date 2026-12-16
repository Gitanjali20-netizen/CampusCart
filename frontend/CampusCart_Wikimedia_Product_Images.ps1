$ErrorActionPreference = 'Continue'
$ImageFolder = Join-Path $PSScriptRoot 'images'
New-Item -ItemType Directory -Force -Path $ImageFolder | Out-Null
$headers = @{ 'User-Agent' = 'CampusCartStudentProject/1.0 (educational image downloader)' }

$products = @(
    @{ id = 101; name = 'Arduino UNO Starter Kit'; query = 'Arduino Uno board' },
    @{ id = 139; name = 'Engineering Mathematics Book'; query = 'engineering mathematics textbook' },
    @{ id = 140; name = 'Python Programming Guide'; query = 'Python programming book' },
    @{ id = 141; name = 'ESP8266 NodeMCU Board'; query = 'ESP8266 NodeMCU board' },
    @{ id = 142; name = 'Raspberry Pi Pico'; query = 'Raspberry Pi Pico board' },
    @{ id = 143; name = 'Breadboard 830 Points'; query = 'electronics breadboard' },
    @{ id = 144; name = 'Jumper Wires Kit'; query = 'jumper wires electronics' },
    @{ id = 146; name = 'LDR Sensor Module'; query = 'LDR light sensor module' },
    @{ id = 147; name = 'Bluetooth HC-05 Module'; query = 'HC-05 Bluetooth module' },
    @{ id = 148; name = 'USB Type-C Hub'; query = 'USB-C hub' },
    @{ id = 149; name = 'Engineering Drawing Set'; query = 'technical drawing instruments' },
    @{ id = 150; name = 'Classmate Notebook Pack'; query = 'notebook stationery' },
    @{ id = 151; name = 'A4 Practical File Set'; query = 'A4 document folders' },
    @{ id = 152; name = 'Blue Pen Pack'; query = 'blue ballpoint pens' },
    @{ id = 153; name = 'Highlighter Set'; query = 'highlighter marker pens' },
    @{ id = 154; name = 'Sticky Notes Pack'; query = 'sticky notes' },
    @{ id = 155; name = 'Mechanical Pencil Set'; query = 'mechanical pencils' },
    @{ id = 156; name = 'College Backpack'; query = 'college backpack' },
    @{ id = 157; name = 'Study Desk Lamp'; query = 'desk study lamp' },
    @{ id = 158; name = 'Hostel Storage Box'; query = 'plastic storage box organizer' },
    @{ id = 159; name = 'Electric Extension Board'; query = 'electrical extension board power strip' },
    @{ id = 160; name = 'Stainless Steel Water Bottle'; query = 'stainless steel water bottle' },
    @{ id = 161; name = 'Bedside Organizer'; query = 'bedside organizer' },
    @{ id = 162; name = 'Laundry Bag'; query = 'laundry bag' },
    @{ id = 163; name = 'Badminton Racket'; query = 'badminton racket' },
    @{ id = 164; name = 'Cricket Bat'; query = 'cricket bat' },
    @{ id = 165; name = 'Football'; query = 'football soccer ball' },
    @{ id = 166; name = 'Badminton Shuttle Pack'; query = 'badminton shuttlecock' },
    @{ id = 167; name = 'Skipping Rope'; query = 'skipping rope' },
    @{ id = 168; name = 'Sports Shoes'; query = 'sports shoes' },
    @{ id = 169; name = 'Campus Hoodie'; query = 'hoodie sweatshirt' },
    @{ id = 170; name = 'College T-Shirt'; query = 'plain t shirt' },
    @{ id = 171; name = 'Casual Jeans'; query = 'blue jeans' },
    @{ id = 172; name = 'College Cap'; query = 'baseball cap' },
    @{ id = 173; name = 'Casual Sneakers'; query = 'casual sneakers' },
    @{ id = 174; name = 'Denim Jacket'; query = 'denim jacket' },
    @{ id = 175; name = 'Scientific Calculator'; query = 'scientific calculator' },
    @{ id = 176; name = 'Wireless Headphones'; query = 'wireless headphones' },
    @{ id = 177; name = 'Laptop Sleeve'; query = 'laptop sleeve' },
    @{ id = 178; name = 'Mobile Stand'; query = 'mobile phone stand' },
    @{ id = 179; name = 'Wireless Mouse'; query = 'wireless computer mouse' },
    @{ id = 180; name = 'USB Flash Drive 64GB'; query = 'USB flash drive' },
    @{ id = 181; name = 'Keychain Set'; query = 'keychain' },
    @{ id = 182; name = 'DSA Notes'; query = 'data structures algorithms notes book' },
    @{ id = 183; name = 'Table'; query = 'study table furniture' },
    @{ id = 184; name = 'Sanskar'; query = 'casual shirt clothing' },
    @{ id = 185; name = 'Test calculator'; query = 'scientific calculator' },
    @{ id = 186; name = 'Intex Headphone'; query = 'Intex headphones' }
)

foreach ($p in $products) {
    $destination = Join-Path $ImageFolder ($p.id.ToString() + '.jpg')
    if (Test-Path $destination) {
    Write-Host "Already downloaded. Skipping $($p.id)"
    continue
}
    try {
        $search = [uri]::EscapeDataString($p.query)
        $api = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$search&gsrnamespace=6&gsrlimit=8&prop=imageinfo&iiprop=url&iiurlwidth=800&format=json"
        Write-Host "Searching Commons: $($p.id) - $($p.name)"
        Start-Sleep -Seconds 15
        $result = Invoke-RestMethod -Uri $api -Headers $headers -TimeoutSec 30
        $pages = @($result.query.pages.PSObject.Properties | ForEach-Object { $_.Value })
        $chosen = $null
        foreach ($page in $pages) {
            if ($page.imageinfo -and $page.imageinfo[0].thumburl) { $chosen = $page.imageinfo[0].thumburl; break }
        }
        if (-not $chosen) { throw 'No suitable Commons image result found.' }
        Invoke-WebRequest -Uri $chosen -OutFile $destination -Headers $headers -TimeoutSec 45
        if ((Get-Item $destination).Length -lt 5000) { throw 'Downloaded file is unexpectedly small.' }
        Write-Host "Saved $($p.id).jpg"
    } catch {
        if (Test-Path $destination) { Remove-Item $destination -Force }
        Write-Warning "Could not download $($p.id) ($($p.name)): $($_.Exception.Message)"
    }
}

Write-Host ''
$count = (Get-ChildItem $ImageFolder -Filter '*.jpg' -ErrorAction SilentlyContinue).Count
Write-Host "Finished. JPG files currently in images folder: $count"
Write-Host 'Images are sourced from Wikimedia Commons; inspect relevance and retain attribution/license information for your project.'
