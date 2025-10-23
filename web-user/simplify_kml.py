import sys
from xml.etree import ElementTree as ET
from copy import deepcopy

def simplify_kml(input_path, output_path):
    ET.register_namespace('', "http://www.opengis.net/kml/2.2")
    tree = ET.parse(input_path)
    root = tree.getroot()

    kml_ns = "{http://www.opengis.net/kml/2.2}"
    new_kml = ET.Element(f"{kml_ns}kml")
    new_doc = ET.SubElement(new_kml, f"{kml_ns}Document")
    
    # 只保留基本样式
    basic_styles = ["LineStringStyle", "TrackStyle"]
    for style in root.iter(f"{kml_ns}Style"):
        if style.get("id") in basic_styles:
            new_doc.append(deepcopy(style))
    
    # 只保留路径和关键点
    for placemark in root.iter(f"{kml_ns}Placemark"):
        name = placemark.find(f"{kml_ns}name")
        line = placemark.find(f"{kml_ns}LineString")
        point = placemark.find(f"{kml_ns}Point")
        
        if line is not None or (point is not None and name is not None and name.text in ["起点", "终点"]):
            new_placemark = ET.SubElement(new_doc, f"{kml_ns}Placemark")
            if name is not None:
                new_placemark.append(deepcopy(name))
            if line is not None:
                new_placemark.append(deepcopy(line))
            if point is not None:
                new_placemark.append(deepcopy(point))

    # 确保写入UTF-8编码
    tree = ET.ElementTree(new_kml)
    tree.write(output_path, encoding="utf-8", xml_declaration=True)
    
    # 修复自闭合标签问题
    with open(output_path, "r+", encoding="utf-8") as f:
        content = f.read()
        content = content.replace("/>", "></LineString>").replace("/>", "></Point>")
        f.seek(0)
        f.write(content)
        f.truncate()

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("用法: python simplify_kml.py input.kml [output.kml]")
        sys.exit(1)
    input_path = sys.argv[1]
    output_path = sys.argv[2] if len(sys.argv) > 2 else input_path.replace('.kml', '_simple.kml')
    simplify_kml(input_path, output_path)
    print(f"已生成: {output_path}")