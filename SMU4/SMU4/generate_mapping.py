import json
import uuid

# Read the mapping.json file
with open('D:\\VIRUS\\SMU_V1.04-master\\SMU4\\SMU4\\mapping.json', 'r', encoding='utf-8') as f:
    data = json.load(f)

# Initialize lists for each table
provinces = []
communes = []
zones = []
collines_quarters = []

# Track IDs for foreign keys
province_id_map = {}
commune_id_map = {}
zone_id_map = {}

# Process provinces
for province in data['provinces']:
    province_id = str(uuid.uuid4())
    province_name = province['name']
    
    provinces.append({
        "province_id": province_id,
        "province_name": province_name
    })
    
    province_id_map[province_name] = province_id
    
    # Process communes
    for commune in province['communes']:
        commune_id = str(uuid.uuid4())
        commune_name = commune['name']
        
        communes.append({
            "province_id": province_id,
            "commune_id": commune_id,
            "commune_name": commune_name
        })
        
        commune_id_map[commune_name] = commune_id
        
        # Process zones
        for zone in commune['zones']:
            zone_id = str(uuid.uuid4())
            zone_name = zone['name']
            
            zones.append({
                "commune_id": commune_id,
                "zone_id": zone_id,
                "zone_name": zone_name
            })
            
            zone_id_map[zone_name] = zone_id
            
            # Process collines_quarters
            for colline_quarter in zone['collines_quarters']:
                colline_quarter_id = str(uuid.uuid4())
                colline_quarter_name = colline_quarter
                
                collines_quarters.append({
                    "zone_id": zone_id,
                    "colline_quarter_id": colline_quarter_id,
                    "colline_quarter_name": colline_quarter_name
                })

# Write the 5 JSON files
with open('D:\\VIRUS\\SMU_V1.04-master\\SMU4\\SMU4\\provinces.json', 'w', encoding='utf-8') as f:
    json.dump(provinces, f, indent=2, ensure_ascii=False)

with open('D:\\VIRUS\\SMU_V1.04-master\\SMU4\\SMU4\\communes.json', 'w', encoding='utf-8') as f:
    json.dump(communes, f, indent=2, ensure_ascii=False)

with open('D:\\VIRUS\\SMU_V1.04-master\\SMU4\\SMU4\\zones.json', 'w', encoding='utf-8') as f:
    json.dump(zones, f, indent=2, ensure_ascii=False)

with open('D:\\VIRUS\\SMU_V1.04-master\\SMU4\\SMU4\\collines_quarters.json', 'w', encoding='utf-8') as f:
    json.dump(collines_quarters, f, indent=2, ensure_ascii=False)

print("Generated 5 JSON files:")
print(f"- provinces.json: {len(provinces)} records")
print(f"- communes.json: {len(communes)} records")
print(f"- zones.json: {len(zones)} records")
print(f"- collines_quarters.json: {len(collines_quarters)} records")
