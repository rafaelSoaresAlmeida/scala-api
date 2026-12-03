package controllers

import io.swagger.annotations._
import models.User
import play.api.libs.json.{JsError, Json}
import play.api.mvc.{AbstractController, Action, AnyContent, ControllerComponents}
import security.JwtAuthAction
import services.UserService

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
@Api(value = "User", description = "Operations for managing users")
class UserController @Inject()(cc: ControllerComponents,
                               jwtAuthAction: JwtAuthAction, userService: UserService)(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  @ApiOperation(
    value = "Add a new user to the system",
    notes = "Creates a new user in the system",
    response = classOf[User],
    httpMethod = "POST",
    authorizations = Array(new Authorization(value = "bearerAuth"))
  )
  @ApiResponses(Array(
    new ApiResponse(code = 201, message = "User created successfully", response = classOf[User]),
    new ApiResponse(code = 400, message = "Invalid JSON data"),
    new ApiResponse(code = 401, message = "Unauthorized - JWT token required")
  ))
  @ApiImplicitParams(Array(
    new ApiImplicitParam(
      name = "body",
      value = "User object to be created",
      required = true,
      dataType = "models.User",
      paramType = "body"
    )
  ))
  def addUser(): Action[AnyContent] = jwtAuthAction.async { implicit request =>
    request.body.asJson match {
      case Some(json) =>
        json.validate[User].fold(
          errors => Future.successful(BadRequest(Json.obj("error" -> JsError.toJson(errors)))),
          user => userService.addUser(user).map(created => Created(Json.toJson(created)))
        )
      case None =>
        Future.successful(BadRequest(Json.obj("error" -> "Invalid Json")))
    }
  }

  @ApiOperation(
    value = "Get all users",
    notes = "Returns a list of all users in the system",
    response = classOf[User],
    responseContainer = "List",
    httpMethod = "GET",
    authorizations = Array(new Authorization(value = "bearerAuth"))
  )
  @ApiResponses(Array(
    new ApiResponse(code = 200, message = "List of users retrieved successfully", response = classOf[User], responseContainer = "List"),
    new ApiResponse(code = 401, message = "Unauthorized - JWT token required")
  ))
  def getAll: Action[AnyContent] = jwtAuthAction.async {
    userService.getAll.map(users => Ok(Json.toJson(users)))
  }

  @ApiOperation(
    value = "Get user by name",
    notes = "Returns a user or list of users matching the given name",
    response = classOf[User],
    responseContainer = "List",
    httpMethod = "GET"
  )
  @ApiResponses(Array(
    new ApiResponse(code = 200, message = "User(s) found", response = classOf[User], responseContainer = "List"),
    new ApiResponse(code = 404, message = "User not found")
  ))
  @ApiImplicitParams(Array(
    new ApiImplicitParam(
      name = "name",
      value = "Name of the user to search for",
      required = true,
      dataType = "String",
      paramType = "path"
    )
  ))
  def getByName(name: String): Action[AnyContent] = Action.async {
    userService.getByName(name).map(users => Ok(Json.toJson(users)))
  }

  @ApiOperation(
    value = "Delete a user",
    notes = "Deletes a user by their ID",
    httpMethod = "DELETE"
  )
  @ApiResponses(Array(
    new ApiResponse(code = 204, message = "User deleted successfully"),
    new ApiResponse(code = 404, message = "User not found")
  ))
  @ApiImplicitParams(Array(
    new ApiImplicitParam(
      name = "id",
      value = "ID of the user to delete",
      required = true,
      dataType = "Long",
      paramType = "path"
    )
  ))
  def deleteUser(id: Long): Action[AnyContent] = Action.async {
    userService.deleteUser(id).map {
      case true => NoContent
      case false => NotFound(Json.obj("error" -> s"User with id $id not found"))
    }
  }
}
