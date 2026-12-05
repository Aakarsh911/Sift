package dev.sift.api.controller;

/** HTTP endpoints for documents (upload first; list and chat later). */
public class DocumentController {

    /*
     * AFTER DocumentService.upload exists:
     *
     * @RestController
     * @RequestMapping("/documents")
     * public class DocumentController {
     *
     *     private final DocumentService documentService;
     *
     *     // constructor injection
     *
     *     @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
     *     public DocumentDto upload(@RequestParam("file") MultipartFile file) {
     *         return documentService.upload(file);
     *     }
     * }
     */
}