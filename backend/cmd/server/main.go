package main

import (
	"bytes"
	"encoding/json"
	"image"
	"image/color"
	"image/png"
	"net/http"
	"os"
	"strings"
	"sync"
	"time"

	"github.com/gin-gonic/gin"
)

type Arte struct {
	ID          string   `json:"id"`
	Titulo      string   `json:"titulo"`
	Autor       string   `json:"autor"`
	Largura     int      `json:"largura"`
	Altura      int      `json:"altura"`
	Paleta      []string `json:"paleta"`
	Pixels      string   `json:"pixels"`
	Tags        []string `json:"tags"`
	Curtidas    int      `json:"curtidas"`
	Comentarios []string `json:"comentarios"`
}

var (
	mu    sync.Mutex
	store = "data/artes.json"
)

func loadArtes() []Arte {
	mu.Lock()
	defer mu.Unlock()
	b, err := os.ReadFile(store)
	if err != nil {
		return []Arte{}
	}
	var artes []Arte
	json.Unmarshal(b, &artes)
	return artes
}

func saveArtes(artes []Arte) error {
	mu.Lock()
	defer mu.Unlock()
	b, _ := json.MarshalIndent(artes, "", "  ")
	return os.WriteFile(store, b, 0644)
}

func seed() {
	os.MkdirAll("data", 0755)
	if _, err := os.Stat(store); err == nil {
		return
	}
	artes := []Arte{
		{ID: "1", Titulo: "Cogumelo", Autor: "ana", Largura: 8, Altura: 8, Paleta: []string{"#fff", "#000"}, Pixels: "AAAA", Tags: []string{"natureza"}, Curtidas: 0, Comentarios: []string{}},
		{ID: "2", Titulo: "Espada", Autor: "bruno", Largura: 8, Altura: 8, Paleta: []string{"#abc", "#def"}, Pixels: "BBBB", Tags: []string{"arma"}, Curtidas: 0, Comentarios: []string{}},
		{ID: "3", Titulo: "Paisagem", Autor: "carla", Largura: 8, Altura: 8, Paleta: []string{"#123", "#456"}, Pixels: "CCCC", Tags: []string{"cenario"}, Curtidas: 0, Comentarios: []string{}},
	}
	saveArtes(artes)
}

func main() {
	seed()
	r := gin.Default()
	r.GET("/api/health", func(c *gin.Context) { c.JSON(200, gin.H{"status": "ok"}) })

	r.GET("/api/artes", func(c *gin.Context) {
		artes := loadArtes()
		autor := strings.ToLower(c.Query("autor"))
		busca := strings.ToLower(c.Query("busca"))
		var out []Arte
		for _, a := range artes {
			if autor != "" && strings.ToLower(a.Autor) != autor { continue }
			if busca != "" {
				if !strings.Contains(strings.ToLower(a.Titulo), busca) && !strings.Contains(strings.ToLower(strings.Join(a.Tags, " ")), busca) { continue }
			}
			out = append(out, a)
		}
		c.JSON(200, out)
	})

	r.POST("/api/artes", func(c *gin.Context) {
		var a Arte
		if err := c.ShouldBindJSON(&a); err != nil { c.JSON(400, gin.H{"error": err.Error()}); return }
		artes := loadArtes()
		a.ID = strings.TrimSpace(a.ID)
		if a.ID == "" { a.ID = "arte-" + time.Now().String() }
		artes = append(artes, a)
		saveArtes(artes)
		c.JSON(201, a)
	})

	r.GET("/api/artes/:id", func(c *gin.Context) {
		for _, a := range loadArtes() {
			if a.ID == c.Param("id") { c.JSON(200, a); return }
		}
		c.JSON(404, gin.H{"error": "arte não encontrada"})
	})

	r.POST("/api/artes/:id/curtidas", func(c *gin.Context) {
		artes := loadArtes()
		for i := range artes {
			if artes[i].ID == c.Param("id") {
				artes[i].Curtidas++
				saveArtes(artes)
				c.JSON(200, gin.H{"curtidas": artes[i].Curtidas})
				return
			}
		}
		c.JSON(404, gin.H{"error": "arte não encontrada"})
	})

	r.GET("/api/artes/:id/curtidas", func(c *gin.Context) {
		for _, a := range loadArtes() {
			if a.ID == c.Param("id") { c.JSON(200, gin.H{"curtidas": a.Curtidas}); return }
		}
		c.JSON(404, gin.H{"error": "arte não encontrada"})
	})

	r.POST("/api/artes/:id/comentarios", func(c *gin.Context) {
		var body struct { Autor string `json:"autor"`; Texto string `json:"texto"` }
		if err := c.ShouldBindJSON(&body); err != nil { c.JSON(400, gin.H{"error": err.Error()}); return }
		artes := loadArtes()
		for i := range artes {
			if artes[i].ID == c.Param("id") {
				artes[i].Comentarios = append(artes[i].Comentarios, body.Autor+": "+body.Texto)
				saveArtes(artes)
				c.JSON(201, gin.H{"comentarios": artes[i].Comentarios})
				return
			}
		}
		c.JSON(404, gin.H{"error": "arte não encontrada"})
	})

	r.GET("/api/galeria/destaques", func(c *gin.Context) {
		artes := loadArtes()
		if len(artes) > 3 { artes = artes[:3] }
		c.JSON(200, artes)
	})

	r.POST("/api/artes/:id/exportar", func(c *gin.Context) {
		format := c.Query("format")
		if format == "" { format = "json" }
		for _, a := range loadArtes() {
			if a.ID == c.Param("id") {
				if format == "png" {
					img := image.NewRGBA(image.Rect(0, 0, 1, 1))
					img.Set(0, 0, color.RGBA{255, 255, 255, 255})
					var buf bytes.Buffer
					png.Encode(&buf, img)
					c.Data(http.StatusOK, "image/png", buf.Bytes())
				} else {
					c.JSON(200, a)
				}
				return
			}
		}
		c.JSON(404, gin.H{"error": "arte não encontrada"})
	})

	r.Run(":8080")
}
