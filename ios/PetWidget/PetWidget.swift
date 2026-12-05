import WidgetKit
import SwiftUI
import UIKit
struct PetEntry: TimelineEntry { let date:Date; let pet:String; let frame:Int }
struct PetProvider: TimelineProvider {
    let pet:String
    func placeholder(in context:Context)->PetEntry { PetEntry(date:Date(),pet:pet,frame:0) }
    func getSnapshot(in context:Context,completion:@escaping(PetEntry)->Void) { completion(placeholder(in:context)) }
    func getTimeline(in context:Context,completion:@escaping(Timeline<PetEntry>)->Void) {
        let now=Date();let entries=(0..<4).map { PetEntry(date:now.addingTimeInterval(Double($0)*1800),pet:pet,frame:$0) };completion(Timeline(entries:entries,policy:.after(now.addingTimeInterval(7200))))
    }
}
struct PetWidgetView: View {
    let entry:PetEntry
    var body:some View {
        VStack(spacing:4) {
            let name=entry.pet=="cat" ? "cat_\(entry.frame==3 ? "sleep" : "idle")_\(entry.frame)" : "butterfly_orange_\(entry.frame*2)"
            if let url=Bundle.main.url(forResource:name,withExtension:"png"),let im=UIImage(contentsOfFile:url.path) { Image(uiImage:im).resizable().interpolation(entry.pet=="cat" ? .none : .high).scaledToFit() } else { Image(systemName:"heart.fill") }
            Text(entry.pet=="cat" ? "My cat" : "My butterfly").font(.caption.bold())
            Text("Munir Rahman's PET").font(.system(size:9)).foregroundStyle(.secondary)
        }.padding(5).containerBackground(for:.widget) { Color(red:0.12,green:0.29,blue:0.23) }.foregroundStyle(.white)
    }
}
struct CatWidget: Widget { var body:some WidgetConfiguration { StaticConfiguration(kind:"PetCat",provider:PetProvider(pet:"cat")) { PetWidgetView(entry:$0) }.configurationDisplayName("PET • Cat").description("A little cat on your Home Screen.").supportedFamilies([.systemSmall,.systemMedium]) } }
struct ButterflyWidget: Widget { var body:some WidgetConfiguration { StaticConfiguration(kind:"PetButterfly",provider:PetProvider(pet:"butterfly")) { PetWidgetView(entry:$0) }.configurationDisplayName("PET • Butterfly").description("A butterfly on your Home Screen.").supportedFamilies([.systemSmall,.systemMedium]) } }
@main struct PetWidgets: WidgetBundle { var body:some Widget { CatWidget();ButterflyWidget() } }
