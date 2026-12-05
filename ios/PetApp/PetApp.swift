import SwiftUI
import Combine
import UIKit
@main struct PetApp: App { var body: some Scene { WindowGroup { PetHome() } } }
struct PetHome: View {
    @State private var choice = "cat"
    @State private var target: CGPoint? = nil
    @State private var position: CGPoint = .zero
    @State private var direction: CGFloat = 1
    @State private var angle: Double = 0
    @State private var time: Double = 0
    @State private var paused = false
    @State private var about = false
    let timer = Timer.publish(every: 1.0/30.0, on: .main, in: .common).autoconnect()
    var body: some View {
        VStack(spacing: 12) {
            Text("Munir Rahman's PET").font(.title2.bold())
            Text("CAT & BUTTERFLY  •  Eng.Munir Rahman").font(.caption).foregroundStyle(.secondary)
            GeometryReader { geo in
                ZStack {
                    RoundedRectangle(cornerRadius: 24).fill(RadialGradient(colors: [Color(red:0.26,green:0.48,blue:0.30),Color(red:0.05,green:0.18,blue:0.15)],center:.center,startRadius:5,endRadius:340))
                    let moving = target.map { hypot($0.x-position.x,$0.y-position.y)>5 } ?? true
                    let name = choice == "cat" ? "cat_\(moving ? "walk" : "idle")_\(Int(time*8)%4)" : "butterfly_\(choice)_\(Int(time*15)%12)"
                    Sprite(name: name).frame(width:110,height:110).scaleEffect(x:choice == "cat" ? direction : 1,y:1).rotationEffect(.degrees(choice == "cat" ? 0 : angle)).position(position == .zero ? CGPoint(x:geo.size.width/2,y:geo.size.height/2) : position)
                }.clipped().contentShape(Rectangle()).gesture(DragGesture(minimumDistance:0).onChanged { target = $0.location })
                .onReceive(timer) { _ in
                    guard !paused else { return }; time += 1.0/30
                    if position == .zero { position = CGPoint(x:geo.size.width/2,y:geo.size.height/2) }
                    let desired = target ?? CGPoint(x:geo.size.width*(0.5+0.29*sin(time*0.7)), y:geo.size.height*(0.5+0.22*cos(time*0.8)))
                    let dx=desired.x-position.x, dy=desired.y-position.y, d=hypot(dx,dy)
                    if d>1 { let step=min(d,choice == "cat" ? 3.0 : 5.0); position.x += dx/d*step; position.y += dy/d*step; if abs(dx)>1 { direction=dx>0 ? 1 : -1 }; angle=atan2(dy,dx)*180 / .pi+90 }
                    position.x=max(0,min(geo.size.width,position.x)); position.y=max(0,min(geo.size.height,position.y))
                }
            }
            Picker("Pet",selection:$choice) { Text("Cat").tag("cat");Text("Orange").tag("orange");Text("Blue").tag("blue") }.pickerStyle(.segmented)
            HStack { Button("Free roam") { target=nil;paused=false }; Spacer(); Button(paused ? "Resume" : "Pause") { paused.toggle() };Spacer();Button("About") { about=true } }.buttonStyle(.bordered)
            Text("Add Cat or Butterfly from the iOS widget gallery to keep a pet visible on your Home Screen.").font(.footnote).foregroundStyle(.secondary).multilineTextAlignment(.center)
        }.padding().alert("Munir Rahman's PET 2.0",isPresented:$about) { Button("Close",role:.cancel){} } message:{Text("Developer & company: Eng.Munir Rahman\nPhone: +93711717893\nEmail: munirrahmanrahmani0@gmail.com\nOffline companion. iOS widgets do not continuously roam over other apps.")}
    }
}
struct Sprite: View { let name:String; var body:some View { if let url=Bundle.main.url(forResource:name,withExtension:"png"),let image=UIImage(contentsOfFile:url.path) { Image(uiImage:image).resizable().interpolation(name.hasPrefix("cat") ? .none : .high).scaledToFit() } else { Image(systemName:name.hasPrefix("cat") ? "pawprint.fill" : "leaf.fill").resizable().scaledToFit() } } }
