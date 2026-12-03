package controllers

import io.swagger.annotations._
import play.api.libs.json._
import play.api.mvc._
import security.JwtAuthAction
import services.JwtService

import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
@Api(value = "Authentication", description = "Authentication operations")
class AuthController @Inject()(
                                cc: ControllerComponents,
                                jwtService: JwtService,
                                jwtAuthAction: JwtAuthAction
                              )(implicit ec: ExecutionContext) extends AbstractController(cc) {

  @ApiOperation(
    value = "User login",
    notes = "Authenticates a user and returns a JWT token",
    response = classOf[LoginResponse],
    httpMethod = "POST"
  )
  @ApiResponses(Array(
    new ApiResponse(code = 200, message = "Authentication successful", response = classOf[LoginResponse]),
    new ApiResponse(code = 401, message = "Invalid credentials")
  ))
  @ApiImplicitParams(Array(
    new ApiImplicitParam(
      name = "body",
      value = "User credentials",
      required = true,
      dataType = "controllers.LoginRequest",
      paramType = "body"
    )
  ))
  def login(): Action[JsValue] = Action.async(parse.json) { request =>
    val user = (request.body \ "user").asOpt[String]
    val password = (request.body \ "password").asOpt[String]

    // Simulação de validação assíncrona no banco
    Future.successful {
      (user, password) match {
        case (Some("batata"), Some("potato")) =>
          val token = jwtService.generateToken(userId = "batata", role = "ADMIN")
          Ok(Json.obj("token" -> token))
        case _ =>
          Unauthorized(Json.obj("erro" -> "Invalid Credentials"))
      }
    }
  }

}

// DTOs for Swagger documentation
case class LoginRequest(
  @ApiModelProperty(value = "Username", example = "batata", required = true)
  user: String,
  @ApiModelProperty(value = "Password", example = "potato", required = true)
  password: String
)

case class LoginResponse(
  @ApiModelProperty(value = "JWT token")
  token: String
)