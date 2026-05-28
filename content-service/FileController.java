@RestController
@RequestMapping("/content/file")
public class FileController {
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        MinioClient minioClient = MinioClient.builder()
                .endpoint("http://192.168.48.200:9000")
                .credentials("admin", "password123")
                .build();
        String objectName = UUID.randomUUID() + file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
        minioClient.putObject(PutObjectArgs.builder().bucket("short-video").object(objectName)
                .stream(file.getInputStream(), file.getSize(), -1).contentType(file.getContentType()).build());
        return "http://192.168.48.200:9000/short-video/" + objectName;
    }
}