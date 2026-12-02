import json

def convert_json_to_sql(json_file, table_name, columns, output_file):
    with open(json_file, 'r', encoding='utf-8') as f:
        data = json.load(f)
    
    with open(output_file, 'w', encoding='utf-8') as f:
        # Drop table if exists
        f.write(f"-- Drop table if exists\n")
        f.write(f"DROP TABLE IF EXISTS {table_name};\n\n")
        
        # Create table
        col_defs = ", ".join([f"{col} VARCHAR(255)" for col in columns])
        f.write(f"-- Create table {table_name}\n")
        f.write(f"CREATE TABLE {table_name} (\n")
        f.write(f"    {col_defs}\n")
        f.write(");\n\n")
        
        # Insert data with ON CONFLICT DO NOTHING
        f.write(f"-- Insert data into {table_name}\n")
        f.write(f"INSERT INTO {table_name} ({', '.join(columns)}) VALUES \n")
        
        values = []
        for item in data:
            val_list = [f"'{item[col]}'" for col in columns]
            values.append(f"({', '.join(val_list)})")
        
        f.write(',\n'.join(values) + "\n")
        f.write(f"ON CONFLICT DO NOTHING;\n")

# Convert communes
convert_json_to_sql(
    '../zJSON/communes.json',
    'communes',
    ['province_id', 'commune_id', 'commune_name'],
    'zSQL/communes.sql'
)

# Convert zones
convert_json_to_sql(
    '../zJSON/zones.json',
    'zones',
    ['commune_id', 'zone_id', 'zone_name'],
    'zSQL/zones.sql'
)

# Convert collines_quarters
convert_json_to_sql(
    '../zJSON/collines_quarters.json',
    'collines_quarters',
    ['zone_id', 'colline_quarter_id', 'colline_quarter_name'],
    'zSQL/collines_quarters.sql'
)

print("Conversion completed!")
