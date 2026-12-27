package main

import (
	"net/http"

	"github.com/gin-gonic/gin"
)

type Artwork struct {
	ID    int    `json:"id"`
	Title string `json:"title"`
	Image string `json:"image"`
}

var artworks = []Artwork{
	{ID: 1, Title: "Sunset", Image: "sunset.png"},
	{ID: 2, Title: "Cat", Image: "cat.png"},
}

func main() {
	r := gin.Default()
	r.GET("/gallery", func(c *gin.Context) {
		c.JSON(http.StatusOK, artworks)
	})
	r.Run(":8080")
}
